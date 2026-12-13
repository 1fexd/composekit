package fe.composekit.core

import android.content.pm.Signature
import java.security.MessageDigest

public fun checkSignature(
    packageSignatureInfo: PackageSignatureInfo,
    storedSignature: StoredSignature
): PackageSignatureCheckResult {
    if (packageSignatureInfo is PackageSignatureInfo.History) {
        if (storedSignature !is StoredSignature.SingleSigner) {
            return PackageSignatureCheckResult.Incompatible
        }
        return checkHistorySigners(packageSignatureInfo, storedSignature)
    }
    if (packageSignatureInfo is PackageSignatureInfo.MultipleSigners) {
        if (storedSignature !is StoredSignature.MultipleSigners) {
            return PackageSignatureCheckResult.Incompatible
        }
        return checkMultipleSigners(packageSignatureInfo, storedSignature)
    }
    return PackageSignatureCheckResult.Mismatch
}

internal fun checkHistorySigners(
    packageSignatureInfo: PackageSignatureInfo.History,
    storedSignature: StoredSignature.SingleSigner
): PackageSignatureCheckResult {
    val storedSignatureHash = storedSignature.signature.bytes
    val reversedSignatures = packageSignatureInfo.signatures.reversed()

    for ([index, signature] in reversedSignatures.withIndex()) {
        val signatureHash = sha256(signature.toByteArray())
        if (!storedSignatureHash.contentEquals(signatureHash)) continue
        if (index == 0) return PackageSignatureCheckResult.Valid

        val latestSignature = sha256(reversedSignatures.first().toByteArray()).toHexString()
        return PackageSignatureCheckResult.ValidButRotated(HexSha256Hash(latestSignature))
    }

    return PackageSignatureCheckResult.Mismatch
}

internal fun checkMultipleSigners(
    packageSignatureInfo: PackageSignatureInfo.MultipleSigners,
    storedSignature: StoredSignature.MultipleSigners
): PackageSignatureCheckResult {
    if (packageSignatureInfo.signatures.size != storedSignature.signatures.size) {
        return PackageSignatureCheckResult.Mismatch
    }

    val signatureHashes = packageSignatureInfo.signatures.mapTo(HashSet()) {
        sha256(it.toByteArray()).toHexString()
    }
    val storedSignatureHashes = storedSignature.signatures.mapTo(HashSet()) { it.value }
    if (signatureHashes != storedSignatureHashes) return PackageSignatureCheckResult.Mismatch
    return PackageSignatureCheckResult.Valid
}

private fun sha256(input: ByteArray): ByteArray {
    return MessageDigest.getInstance("SHA-256").digest(input)
}

public sealed interface PackageSignatureCheckResult {
    public data object NotInstalled : PackageSignatureCheckResult
    public data object Mismatch : PackageSignatureCheckResult
    public data object Incompatible : PackageSignatureCheckResult
    public data class ValidButRotated(val latest: HexSha256Hash) : PackageSignatureCheckResult
    public data object Valid : PackageSignatureCheckResult
}

public sealed interface StoredSignature {
    public class MultipleSigners(public val signatures: List<HexSha256Hash>) : StoredSignature
    public class SingleSigner(public val signature: HexSha256Hash) : StoredSignature
}

@JvmInline
public value class HexSha256Hash(public val value: String) {
    public val bytes: ByteArray
        get() = value.hexToByteArray()

    init {
        require(value.length == 64) { "Hex-encoded SHA256 hash must be 64 characters long, but was ${value.length}!" }
        require(value.all { it in "0123456789abcdef" }) { "Hex-encoded SHA256 must only include lowercase hexadecimal characters, but was '$value'" }
    }
}


public sealed interface PackageSignatureInfo {
    public class MultipleSigners(public val signatures: Array<Signature>) : PackageSignatureInfo {
        init {
            require(signatures.isNotEmpty()) { "Signatures must not be empty" }
        }
    }

    // 0 = original cert, last = latest
    public class History(public val signatures: Array<Signature>) : PackageSignatureInfo {
        init {
            require(signatures.isNotEmpty()) { "Signatures must not be empty" }
        }
    }
}
