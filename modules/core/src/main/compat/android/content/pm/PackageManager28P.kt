package android.content.pm

import fe.composekit.core.AndroidVersion
import fe.composekit.core.PackageSignatureCheckResult
import fe.composekit.core.PackageSignatureInfo
import fe.composekit.core.StoredSignature
import fe.composekit.core.checkSignature
import fe.composekit.flag.PackageInfoFlags

@Deprecated("Migrate to getSignatureInfo API")
public fun PackageManager.getSignature(packageName: String): Signature? {
    @Suppress("DEPRECATION") val flag = if (AndroidVersion.isAtLeastApi28P()) PackageManager.GET_SIGNING_CERTIFICATES
    else PackageManager.GET_SIGNATURES

    val info = getPackageInfo(packageName, flag)

    @Suppress("DEPRECATION")
    return if (AndroidVersion.isAtLeastApi28P()) info.signingInfo?.signingCertificateHistory?.firstOrNull()
    else info.signatures?.firstOrNull()
}

public fun PackageManager.getSignatureInfo(packageName: String): PackageSignatureInfo? {
    if (AndroidVersion.isAtLeastApi28P()) {
        val info = getPackageInfoCompatOrNull(packageName, PackageInfoFlags.GET_SIGNING_CERTIFICATES)
        val signingInfo = info?.signingInfo ?: return null
        if (signingInfo.hasMultipleSigners()) {
            return PackageSignatureInfo.MultipleSigners(signingInfo.apkContentsSigners)
        }
        return PackageSignatureInfo.History(signingInfo.signingCertificateHistory)
    }

    val info = getPackageInfoCompatOrNull(packageName, PackageInfoFlags.GET_SIGNATURES)
    val signatures = info?.signatures ?: return null
    return PackageSignatureInfo.MultipleSigners(signatures)
}

public fun PackageManager.checkSignature(
    packageName: String,
    storedSignature: StoredSignature
): PackageSignatureCheckResult {
    val info = getSignatureInfo(packageName) ?: return PackageSignatureCheckResult.NotInstalled
    return checkSignature(info, storedSignature)
}
