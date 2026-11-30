package crypto.algorithms

import java.io.File
import java.io.InputStream
import java.math.BigInteger
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.security.Security
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.io.path.*

/**
 * Backend implementation for digital signature generation, verification, and RSA key management.
 *
 * Uses `SHA3-512` stream hashing combined with custom RSA encryption from [FourthSolution]
 * and bundles signed artifacts into standalone `.zip` archives.
 *
 * @see FourthSolution
 */
class FifthSolution {
    val name: String = "DSA generator"

    /**
     * Returns the display identifier of this cryptographic module.
     *
     * @return Module name string.
     */
    fun whoAmI(): String {
        return name
    }


    //////// variables ////////

    val keyMaker = FourthSolution()

    /**
     * Holds filesystem attributes extracted from a target document.
     *
     * @property name File name including extension.
     * @property path Absolute filesystem path to the file.
     * @property type Detected MIME type or file extension.
     * @property sizeBytes Total file size in bytes.
     * @property createdAt Formatted creation timestamp.
     * @property modifiedAt Formatted last-modification timestamp.
     */
    data class FileMetadata(
        val name: String,
        val path: String,
        val type: String,
        val sizeBytes: Long,
        val createdAt: String,
        val modifiedAt: String
    )

    var file: File? = null
        private set
    var fileMetadata: FileMetadata? = null
        private set
    var inputFilePath: String = """C:\file.txt""" // paths must be in raw string format """..."""
    var outputFilePath: String = """"C:\UTB\AP3KR\forwardOutputHere\""""
    var keyFilePath: String = """"""

    // all hash algorithms available in local runtime environment
    val supportedHashAlgorithms = Security.getAlgorithms("MessageDigest").sorted()
    var fileHash: String = ""
    var encryptedFileHash: String = ""

    var privateKey: Pair<BigInteger, BigInteger>? = null
    var publicKey: Pair<BigInteger, BigInteger>? = null


    //////// signature functions ////////

    /**
     * Signs the file specified by [inputFilePath] using the RSA key pair located in [keyFilePath]
     * and packages the result into a `.zip` archive inside [outputFilePath].
     *
     * Workflow:
     * 1. Validates and loads the target file via [loadFile].
     * 2. Parses `.priv` and `.pub` keys via [setupSignature].
     * 3. Computes a `SHA3-512` digest, encrypts it with the private key, and Base64-encodes the signature.
     * 4. Bundles the original document, `key.pub`, and `.sign` file into `<filename>.zip`.
     *
     * @return `true` if the file was signed and archived successfully, `false` otherwise.
     * @see FourthSolution
     * @see createZipArchive
     */
    fun signThisFile(): Boolean {
        val cleanOutputDir = outputFilePath.trim().removeSurrounding("\"")
        val cleanKeyDir = keyFilePath.trim().removeSurrounding("\"")
        if (cleanOutputDir.isBlank() || cleanKeyDir.isBlank()) return false

        if (!loadFile() || !setupSignature(cleanKeyDir)) return false

        return try {
            val fileToSign = file!!.toPath()
            fileHash = getFileHashCode()
            encryptedFileHash = encryptHash(fileHash)

            val base64Signature = Base64.getEncoder().encodeToString(encryptedFileHash.toByteArray(Charsets.UTF_8))
            val publicKeyPath = Path(cleanKeyDir, "key.pub")
            val targetZipPath = Path(cleanOutputDir, "${fileToSign.name}.zip")
            targetZipPath.parent?.createDirectories()

            val signContent = "RSA_SHA3-512 $base64Signature"

            createZipArchive(
                zipPath = targetZipPath,
                filesToInclude = listOf(fileToSign, publicKeyPath),
                textEntries = mapOf("${targetZipPath.name}.sign" to signContent)
            )
        } catch (e: Exception) {
            println("signThisFile() Error: ${e.message}")
            false
        }
    }

    /**
     * Verifies the digital signature inside a signed `.zip` archive against a public RSA key.
     */
    fun verifySignature() {
        TODO()
    }

    /**
     * Generates a fresh RSA key pair and exports `key.priv` and `key.pub` into a timestamped
     * subdirectory (`key_export_yyyy-MM-dd_HH_mm_ss`) inside [outputFilePath].
     *
     * Also updates [keyFilePath] to point to the newly created export directory.
     *
     * @return `true` if both key files were generated and written to disk, `false` otherwise.
     * @see keyGen
     * @see generateKeyFile
     */
    fun exportKeys(): Boolean {
        val cleanPath = outputFilePath.trim().removeSurrounding("\"")

        return cleanPath.isNotBlank() && try {
            val keysToTheKingdom = keyGen()
            val currentDateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH_mm_ss"))
            val exportDir = Path(cleanPath, "key_export_$currentDateTime").createDirectories().toString()

            keyFilePath = exportDir
            generateKeyFile("priv", exportDir, keysToTheKingdom.first) && generateKeyFile(
                "pub", exportDir, keysToTheKingdom.second
            )
        } catch (e: Exception) {
            println("exportKeys() Error: ${e.message}")
            false
        }
    }


    //////// file handling functions ////////

    /**
     * Attempts to resolve and validate the target file from [inputFilePath].
     *
     * Updates [file] when the path points to an existing, readable regular file;
     * resets [file] and [fileMetadata] to `null` on failure.
     *
     * @return `true` if the file exists and is readable, `false` otherwise.
     */
    fun loadFile(): Boolean {
        if (inputFilePath.isBlank()) {
            file = null
            fileMetadata = null
            println("no file path provided")
            return false
        }
        val possibleFile = File(inputFilePath.trim().removeSurrounding("\""))

        if (possibleFile.exists() && possibleFile.isFile && possibleFile.canRead()) {
            file = possibleFile
//            fileMetadata = extractMetadata(file!!)
            println("File loaded successfully amaze amaze amaze")
            return true

        } else {
            file = null
            fileMetadata = null
            println("File not found/is unreadable at: ${possibleFile.absolutePath}")
            return false
        }
    }

    /**
     * Extracts filesystem attributes (name, path, type, size, and timestamps) from [target].
     *
     * @param target Existing file to inspect.
     * @return Populated [FileMetadata] instance.
     */
    private fun extractMetadata(target: File): FileMetadata {
        TODO()
    }

    /**
     * Serializes a single RSA key component pair into `RSA <Base64>` format and writes it to disk.
     *
     * @param keyType Key suffix identifier (`"priv"` or `"pub"`).
     * @param path Destination directory path or explicit target file path.
     * @param dedicatedKey Pair of `(modulus, exponent)` representing the RSA key.
     * @return `true` if the key file was successfully written, `false` on invalid input or I/O error.
     */
    fun generateKeyFile(keyType: String, path: String, dedicatedKey: Pair<BigInteger, BigInteger>): Boolean {
        if (path.isBlank() || keyType.isBlank()) return false // technically redundant, better safe than sorry tho

        val fileContent = "RSA " + Base64.getEncoder()
            .encodeToString("${dedicatedKey.first} ${dedicatedKey.second}".toByteArray(Charsets.UTF_8))

        return try {
            val cleanPath = path.trim().removeSurrounding("\"")
            val target = File(cleanPath)
            val keyFile = if (target.isDirectory) {

                File(target, "key.$keyType")
            } else {
                File(cleanPath.removeSuffix(".$keyType") + ".$keyType")
            }


            keyFile.parentFile?.let { Files.createDirectories(it.toPath()) }
            keyFile.writeText(fileContent, Charsets.UTF_8)
            true
        } catch (e: Exception) {
            println("generateKeyFile() Error: ${e.message}")
            false
        }
    }


    //////// HASH functions ////////

    /**
     * Computes the lowercase hexadecimal `SHA3-512` digest of the currently loaded [file].
     *
     * @return 128-character hexadecimal hash string.
     * @throws NullPointerException if [file] has not been loaded via [loadFile].
     * @see getStreamHash
     */
    fun getFileHashCode(): String {
        return file!!.inputStream().use { getStreamHash(it) }
    }

    /**
     * Computes a `SHA3-512` hexadecimal digest from an arbitrary [InputStream] using an 8 KB buffer,
     * allowing files larger than 2 GB to be hashed without loading them entirely into memory.
     *
     * @param input Open byte stream to hash.
     * @return 128-character lowercase hexadecimal hash string.
     */
    fun getStreamHash(input: InputStream): String {
        val digest = MessageDigest.getInstance("SHA3-512")
        val buffer = ByteArray(8192) // to bypass 2GB size limit for single file we use buffer

        var bytesRead = input.read(buffer)
        while (bytesRead != -1) {
            digest.update(buffer, 0, bytesRead)
            bytesRead = input.read(buffer)
        }

        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /**
     * Packages physical files and in-memory UTF-8 text entries into the root of a `.zip` archive.
     *
     * @param zipPath Output destination path for the `.zip` archive.
     * @param filesToInclude List of file paths to stream into the archive root.
     * @param textEntries Map of `entryName -> content` written directly as UTF-8 entries.
     * @return `true` if the archive was created and closed cleanly, `false` if an I/O error occurred.
     */
    fun createZipArchive(
        zipPath: Path, filesToInclude: List<Path>, textEntries: Map<String, String> = emptyMap()
    ): Boolean {
        return try {
            ZipOutputStream(zipPath.outputStream().buffered()).use { zipOut ->
                filesToInclude.forEach { filePath ->
                    zipOut.putNextEntry(ZipEntry(filePath.name))
                    filePath.inputStream().use { input ->
                        input.copyTo(zipOut)
                    }
                    zipOut.closeEntry()
                }

                textEntries.forEach { (entryName, content) ->
                    zipOut.putNextEntry(ZipEntry(entryName))
                    zipOut.write(content.toByteArray(Charsets.UTF_8))
                    zipOut.closeEntry()
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }


    //////// encrypt functions ////////

    /**
     * Parses an `RSA <Base64>` key file into a `(modulus, exponent)` [BigInteger] pair.
     *
     * @param targer Path to the `.priv` or `.pub` key file.
     * @return Decoded RSA key pair, or `null` if parsing fails.
     */
    fun extractKeyFromFile(targer: String): Pair<BigInteger, BigInteger>? {
        TODO()
    }

    /**
     * Loads `key.priv` and `key.pub` from [keyDirPath], decodes their Base64 payloads,
     * and configures [keyMaker] for signing with the private key.
     *
     * @param keyDirPath Directory containing `key.priv` and `key.pub`.
     * @return `true` if both keys were loaded and applied to [keyMaker], `false` otherwise.
     */
    fun setupSignature(keyDirPath: String): Boolean {
        val cleanPath = keyDirPath.trim().removeSurrounding("\"")

        return cleanPath.isNotBlank() && try {
            val dir = File(cleanPath)
            if (!dir.exists() || !dir.isDirectory) return false

            val extPrivateKey =
                File(dir, "key.priv").readText(Charsets.UTF_8).trim().drop(4).trim() // .drop(4) -> "RSA " seq
            val extPublicKey = File(dir, "key.pub").readText(Charsets.UTF_8).trim().drop(4).trim()

            val digestedPrivateKey =
                Base64.getDecoder().decode(extPrivateKey).decodeToString().trim().split(" ").map { it.toBigInteger() }
            privateKey = digestedPrivateKey[0] to digestedPrivateKey[1]

            val digestedPublicKey =
                Base64.getDecoder().decode(extPublicKey).decodeToString().trim().split(" ").map { it.toBigInteger() }
            publicKey = digestedPublicKey[0] to digestedPublicKey[1]

            keyMaker.remotePublicKey = privateKey
            keyMaker.setEncodingType(FourthSolution.EncodingTypes.UTF8)

            privateKey != null && publicKey != null
        } catch (e: Exception) {
            println("setupSignature() Error: ${e.message}")
            false
        }
    }

    /**
     * Configures [keyMaker] with a public key for signature verification.
     *
     * @return `true` if verification setup succeeded, `false` otherwise.
     */
    fun setupVerification(): Boolean {
        TODO("idk")
    }

    /**
     * Generates a new RSA key pair via [keyMaker] using `UTF-8` encoding.
     *
     * @return Pair structured as `(privateKey, publicKey)`, where each key is `(modulus, exponent)`.
     * @see FourthSolution.generateKeys
     */
    fun keyGen(): Pair<Pair<BigInteger, BigInteger>, Pair<BigInteger, BigInteger>> {
        keyMaker.setEncodingType(FourthSolution.EncodingTypes.UTF8)
        keyMaker.generateKeys()
        return (keyMaker.localPrivateKey!! to keyMaker.localPublicKey!!)
    }

    /**
     * Encrypts a hexadecimal [hash] string using the active RSA key configured on [keyMaker].
     *
     * @param hash Hexadecimal digest string to sign.
     * @return Space-separated numeric ciphertext blocks produced by [FourthSolution.encrypt].
     */
    fun encryptHash(hash: String): String {
        return keyMaker.encrypt(hash)
    }

    /**
     * Decrypts an [encryptedHash] string back into its original hexadecimal digest using [keyMaker].
     *
     * @param encryptedHash Ciphertext blocks extracted from a `.sign` payload.
     * @return Decrypted hexadecimal hash string.
     */
    fun decryptHash(encryptedHash: String): String {
        return keyMaker.decrypt(encryptedHash)
    }
}