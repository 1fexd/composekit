package fe.composekit.core

import android.content.pm.Signature
import android.os.Build
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFailure
import assertk.assertions.isInstanceOf
import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.testSuite
import de.infix.testBalloon.integration.robolectric.RobolectricTestSuiteContent
import de.infix.testBalloon.integration.robolectric.robolectric
import de.infix.testBalloon.integration.robolectric.robolectricTestSuite
import java.security.MessageDigest

val PackageSignature_TestSuite by testSuite {
    robolectricTestSuite<PackageSignatureTest>(
        "API level ${Build.VERSION_CODES.P}",
        testConfig = TestConfig.robolectric {
            sdk = Build.VERSION_CODES.P
        }
    )
}

internal class PackageSignatureTest : RobolectricTestSuiteContent({
    testSuite("constructor") {
        val constructors = mapOf<String, (Array<Signature>) -> PackageSignatureInfo>(
            "history" to { PackageSignatureInfo.History(it) },
            "multiple signers" to { PackageSignatureInfo.MultipleSigners(it) },
        )
        for ([name, constructor] in constructors) {
            test("$name rejects empty signatures") {
                val result = runCatching { constructor(emptyArray()) }

                assertThat(result).isFailure().isInstanceOf(IllegalArgumentException::class)
            }
        }
    }

    testSuite("checkSignature") {
        fun historyInfo(vararg certificates: Signature): PackageSignatureInfo.History {
            return PackageSignatureInfo.History(arrayOf(*certificates))
        }

        fun multipleInfo(vararg certificates: Signature): PackageSignatureInfo.MultipleSigners {
            return PackageSignatureInfo.MultipleSigners(arrayOf(*certificates))
        }

        fun certificateHash(value: String): HexSha256Hash {
            val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).toHexString()
            return HexSha256Hash(digest)
        }

        val certificateA = Signature("A".toByteArray())
        val certificateB = Signature("B".toByteArray())
        val certificateC = Signature("C".toByteArray())
        val hashA = certificateHash("A")
        val hashB = certificateHash("B")
        val hashC = certificateHash("C")

        testSuite("historyInfo") {
            val validCases = listOf(
                RobolectricTestCase(
                    name = "latest history pin is valid",
                    actual = historyInfo(certificateA, certificateB, certificateC),
                    stored = StoredSignature.SingleSigner(hashC),
                ),
                RobolectricTestCase(
                    name = "single entry history is valid for its certificate",
                    actual = historyInfo(certificateA),
                    stored = StoredSignature.SingleSigner(hashA),
                ),
            )
            for ((name, actual, stored) in validCases) {
                test(name) {
                    val result = checkSignature(actual, stored)

                    assertThat(result, name).isEqualTo(PackageSignatureCheckResult.Valid)
                }
            }

            val validButRotatedCases = listOf(
                RobolectricTestCase(
                    name = "original history pin reports latest certificate",
                    actual = historyInfo(certificateA, certificateB, certificateC),
                    stored = StoredSignature.SingleSigner(hashA),
                ),
                RobolectricTestCase(
                    name = "intermediate history pin reports latest certificate",
                    actual = historyInfo(certificateA, certificateB, certificateC),
                    stored = StoredSignature.SingleSigner(hashB),
                ),
            )
            for ((name, actual, stored) in validButRotatedCases) {
                test(name) {
                    val result = checkSignature(actual, stored)

                    assertThat(result, name).isEqualTo(PackageSignatureCheckResult.ValidButRotated(hashC))
                }
            }

            val mismatchCases = listOf(
                RobolectricTestCase(
                    name = "unknown history pin is mismatch",
                    actual = historyInfo(certificateA, certificateB, certificateC),
                    stored = StoredSignature.SingleSigner(certificateHash("D")),
                ),
            )
            for ((name, actual, stored) in mismatchCases) {
                test(name) {
                    val result = checkSignature(actual, stored)

                    assertThat(result, name).isEqualTo(PackageSignatureCheckResult.Mismatch)
                }
            }

            val incompatibleCases = listOf(
                RobolectricTestCase(
                    name = "history requires single signer model",
                    actual = historyInfo(certificateA, certificateB, certificateC),
                    stored = StoredSignature.MultipleSigners(listOf(hashA)),
                ),
            )
            for ((name, actual, stored) in incompatibleCases) {
                test(name) {
                    val result = checkSignature(actual, stored)

                    assertThat(result, name).isEqualTo(PackageSignatureCheckResult.Incompatible)
                }
            }
        }

        testSuite("multipleInfo") {
            val validCases = listOf(
                RobolectricTestCase(
                    name = "identical multiple signer set is valid",
                    actual = multipleInfo(certificateA, certificateB),
                    stored = StoredSignature.MultipleSigners(listOf(hashA, hashB)),
                ),
                RobolectricTestCase(
                    name = "multiple signer order does not matter",
                    actual = multipleInfo(certificateA, certificateB),
                    stored = StoredSignature.MultipleSigners(listOf(hashB, hashA)),
                ),
                RobolectricTestCase(
                    name = "one certificate multiple signer model is valid",
                    actual = multipleInfo(certificateA),
                    stored = StoredSignature.MultipleSigners(listOf(hashA)),
                ),
            )
            for ((name, actual, stored) in validCases) {
                test(name) {
                    val result = checkSignature(actual, stored)

                    assertThat(result, name).isEqualTo(PackageSignatureCheckResult.Valid)
                }
            }

            val mismatchCases = listOf(
                RobolectricTestCase(
                    name = "missing actual signer is mismatch",
                    actual = multipleInfo(certificateA),
                    stored = StoredSignature.MultipleSigners(listOf(hashA, hashB)),
                ),
                RobolectricTestCase(
                    name = "unexpected actual signer is mismatch",
                    actual = multipleInfo(certificateA, certificateB, certificateC),
                    stored = StoredSignature.MultipleSigners(listOf(hashA, hashB)),
                ),
                RobolectricTestCase(
                    name = "missing expected signer is mismatch",
                    actual = multipleInfo(certificateA, certificateB),
                    stored = StoredSignature.MultipleSigners(listOf(hashA)),
                ),
                RobolectricTestCase(
                    name = "empty stored signer list is mismatch",
                    actual = multipleInfo(certificateA, certificateB),
                    stored = StoredSignature.MultipleSigners(emptyList()),
                ),
                RobolectricTestCase(
                    name = "duplicate stored pins do not match a different signer set",
                    actual = multipleInfo(certificateA, certificateB),
                    stored = StoredSignature.MultipleSigners(listOf(hashA, hashA)),
                ),
            )
            for ((name, actual, stored) in mismatchCases) {
                test(name) {
                    val result = checkSignature(actual, stored)

                    assertThat(result, name).isEqualTo(PackageSignatureCheckResult.Mismatch)
                }
            }

            val incompatibleCases = listOf(
                RobolectricTestCase(
                    name = "multiple signers requires multiple signer model",
                    actual = multipleInfo(certificateA, certificateB),
                    stored = StoredSignature.SingleSigner(hashA),
                ),
            )
            for ((name, actual, stored) in incompatibleCases) {
                test(name) {
                    val result = checkSignature(actual, stored)

                    assertThat(result, name).isEqualTo(PackageSignatureCheckResult.Incompatible)
                }
            }
        }
    }

    testSuite("hexHash") {
        val values = listOf("01" + "ab".repeat(31), "f".repeat(64))
        for (value in values) {
            test("hex hash decodes and encodes $value") {
                val result = HexSha256Hash(value).bytes.toHexString()

                assertThat(result).isEqualTo(value)
            }
        }

        val invalidValues = listOf(
            "",
            "a".repeat(63),
            "a".repeat(65),
            "A".repeat(64),
            "g".repeat(64),
        )
        for (value in invalidValues) {
            test("hex hash rejects '$value'") {
                val result = runCatching { HexSha256Hash(value) }

                assertThat(result).isFailure().isInstanceOf(IllegalArgumentException::class)
            }
        }
    }
})

private data class RobolectricTestCase(
    val name: String,
    val actual: PackageSignatureInfo,
    val stored: StoredSignature,
)
