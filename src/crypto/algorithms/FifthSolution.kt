package crypto.algorithms

import crypto.models.Solver
import java.io.File
import java.io.InputStream
import java.math.BigInteger
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.BasicFileAttributes
import java.security.MessageDigest
import java.security.Security
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import kotlin.io.path.*


class FifthSolution : Solver() {
    override val name: String = "DSA generator"


    override fun whoAmI(): String {
        return name
    }


    //////// variables ////////

    val keyMaker = FourthSolution()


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
    var keyFilePath: String = """""" // keys are exported here, signature is generated using .pub key from here

    // all hash algorithms available in local runtime environment
    val supportedHashAlgorithms = Security.getAlgorithms("MessageDigest").sorted()
    var fileHash: String = ""
    var encryptedFileHash: String = ""

    var privateKey: Pair<BigInteger, BigInteger>? = null
    var publicKey: Pair<BigInteger, BigInteger>? = null


    //////// signature functions ////////


    fun signHereHereAndHere(): Boolean {
        val cleanOutputDir = outputFilePath.trim().removeSurrounding("\"")
        val cleanKeyDir = keyFilePath.trim().removeSurrounding("\"")
        if (cleanOutputDir.isBlank() || cleanKeyDir.isBlank()) return false

        if (!loadFile() || !setupSignature(cleanKeyDir)) return false

        return try {
            val fileToSign = file!!.toPath()
            fileHash = getFileHashCode()
            println("this is file hash ->> $fileHash")
            encryptedFileHash = encryptHash(fileHash)

            val base64Signature = Base64.getEncoder().encodeToString(encryptedFileHash.toByteArray(Charsets.UTF_8))
//            val publicKeyPath = Path(cleanKeyDir, "key.pub")
            val targetZipPath = Path(cleanOutputDir, "${fileToSign.name}.zip")
            targetZipPath.parent?.createDirectories()

            val signContent = "RSA_SHA3-512 $base64Signature"

            createZipArchive(
                zipPath = targetZipPath,
                filesToInclude = listOf(fileToSign /*, publicKeyPath*/),
                textEntries = mapOf("${fileToSign.name}.sign" to signContent)
            )
        } catch (e: Exception) {
            println("signThisFile() Error: ${e.message}")
            false
        }
    }


    fun verifySignature(zipFilePath: String, pubKeyFilePath: String): Boolean {
        val cleanZipPath = zipFilePath.trim().removeSurrounding("\"")
        if (cleanZipPath.isBlank() || !setupVerification(pubKeyFilePath)) return false

        val zipFile = File(cleanZipPath)

        return !(!zipFile.exists() || !zipFile.isFile) && try {
            ZipFile(zipFile).use { zip ->
                val entries = zip.entries().asSequence().filter { !it.isDirectory }.toList()

                val signEntry = entries.singleOrNull { it.name.endsWith(".sign", ignoreCase = true) } ?: return false
                val docEntry = entries.singleOrNull { !it.name.endsWith(".sign", ignoreCase = true) } ?: return false

                // 1. Načítanie a kontrola hlavičky .sign súboru ("RSA_SHA3-512 <Base64>")
                val rawSignContent =
                    zip.getInputStream(signEntry).bufferedReader(Charsets.UTF_8).use { it.readText().trim() }

                if (!rawSignContent.startsWith("RSA_SHA3-512 ")) return false

                // 2. Dekódovanie Base64 a dešifrovanie hashu verejným kľúčom
                val base64Signature = rawSignContent.removePrefix("RSA_SHA3-512 ").trim()
                val encryptedHash = Base64.getDecoder().decode(base64Signature).decodeToString()
                val decryptedHash = decryptHash(encryptedHash).trim()

                // 3. Výpočet aktuálneho SHA3-512 hashu dokumentu priamo zo streamu v archíve
                val computedHash = zip.getInputStream(docEntry).use { getStreamHash(it) }

                fileHash = computedHash
                encryptedFileHash = encryptedHash

                computedHash.equals(decryptedHash, ignoreCase = true)
            }
        } catch (e: Exception) {
            println("verifySignature() Error: ${e.message}")
            false
        }
    }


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
            fileMetadata = extractMetadata(file!!)

            println("File loaded successfully amaze amaze amaze")
            return true

        } else {
            file = null
            fileMetadata = null
            println("File not found/is unreadable/problem with metadata at: ${possibleFile.absolutePath}")
            return false
        }
    }


    private fun extractMetadata(target: File): FileMetadata {
        val attrs = Files.readAttributes(target.toPath(), BasicFileAttributes::class.java)
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault())

        val fileType = target.extension.takeIf { it.isNotBlank() }?.uppercase() ?: "Bez prípony"

        return FileMetadata(
            name = target.name,
            path = target.absolutePath,
            type = fileType,
            sizeBytes = attrs.size(),
            createdAt = formatter.format(attrs.creationTime().toInstant()),
            modifiedAt = formatter.format(attrs.lastModifiedTime().toInstant())
        )
    }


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


    fun getFileHashCode(): String {
        return file!!.inputStream().use { getStreamHash(it) }
    }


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
            println("createZipArchive() Error: ${e.message}"); false
        }
    }


    //////// encrypt functions ////////


    fun extractKeyFromFile(target: String, mode: String = ""): Pair<BigInteger, BigInteger>? {
        val cleanPath = target.trim().removeSurrounding("\"")
        if (cleanPath.isBlank()) return null

        val targetFile = File(cleanPath)
        val resolvedFile = if (targetFile.isDirectory) {
            val fileName = when (mode.lowercase()) {
                "private", "priv" -> "key.priv"
                "public", "pub" -> "key.pub"
                else -> return null
            }
            File(targetFile, fileName)
        } else {
            targetFile
        }

        return try {
            val parts = resolvedFile.readText(Charsets.UTF_8).trim().split(" ")
            if (parts.size != 2 || parts[0] != "RSA") return null

            val digestedKey =
                Base64.getDecoder().decode(parts[1]).decodeToString().trim().split(" ").map { it.toBigInteger() }

            if (digestedKey.size == 2) (digestedKey[0] to digestedKey[1]) else null
        } catch (e: Exception) {
            println("extractKeyFromFile() Error: ${e.message}")
            null
        }
    }


    fun setupSignature(keyPath: String): Boolean {
        val cleanPath = keyPath.trim().removeSurrounding("\"")

        return cleanPath.isNotBlank() && try {

            val extractedPrivateKey = extractKeyFromFile(cleanPath, "private") ?: return false

            privateKey = extractedPrivateKey.first to extractedPrivateKey.second

            keyMaker.remotePublicKey = privateKey
            keyMaker.setEncodingType(FourthSolution.EncodingTypes.UTF8)

            privateKey != null
        } catch (e: Exception) {
            println("setupSignature() Error: ${e.message}")
            false
        }
    }


    fun setupVerification(pubKeyPath: String): Boolean {
        val cleanPath = pubKeyPath.trim().removeSurrounding("\"")
        return cleanPath.isNotBlank() && try {
            val extractedPublicKey = extractKeyFromFile(cleanPath, "public") ?: return false
            publicKey = extractedPublicKey

            keyMaker.localPrivateKey = publicKey
            keyMaker.setEncodingType(FourthSolution.EncodingTypes.UTF8)
            true
        } catch (e: Exception) {
            println("setupVerification() Error: ${e.message}")
            false
        }
    }

    fun keyGen(): Pair<Pair<BigInteger, BigInteger>, Pair<BigInteger, BigInteger>> {
        keyMaker.setEncodingType(FourthSolution.EncodingTypes.UTF8)
        keyMaker.generateKeys()
        return (keyMaker.localPrivateKey!! to keyMaker.localPublicKey!!)
    }

    fun encryptHash(hash: String): String {
        return keyMaker.encrypt(hash)
    }

    fun decryptHash(encryptedHash: String): String {
        return keyMaker.decrypt(encryptedHash)
    }
}