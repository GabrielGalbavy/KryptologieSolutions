package crypto.algorithms

import java.awt.*
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.io.File
import javax.swing.*
import javax.swing.border.CompoundBorder
import javax.swing.border.EmptyBorder
import javax.swing.border.LineBorder
import javax.swing.filechooser.FileNameExtensionFilter
import kotlin.io.path.Path

class FifthSolutionFrame : JFrame("AP3KR — Digital Signature Algorithm") {

    private val dsa = FifthSolution()

    // Vybrané cesty pre jednotlivé sekcie
    private var keyGenOutputDir: String = ""
    private var signPrivKeyPath: String = ""
    private var verifyZipPath: String = ""
    private var verifyPubKeyPath: String = ""

    // Paleta farieb podľa návrhu
    private val accentMagenta = Color(233, 30, 99)
    private val bgMain = Color(250, 250, 252)
    private val bgCard = Color.WHITE
    private val bgControl = Color(226, 228, 233)
    private val bgControlHover = Color(210, 213, 220)
    private val borderGray = Color(215, 218, 224)
    private val textDark = Color(30, 32, 38)
    private val textMuted = Color(95, 100, 110)

    // UI komponenty
    private lateinit var btnKeyOutPath: JButton
    private lateinit var lblKeyGenStatus: JLabel

    private lateinit var btnFileToSign: JButton
    private lateinit var btnKeyForSign: JButton
    private lateinit var txtMetadata: JTextArea
    private lateinit var lblSignStatus: JLabel

    private lateinit var btnFileToVerify: JButton
    private lateinit var btnPublicKeyFile: JButton
    private lateinit var lblVerifyResult: JLabel
    private lateinit var txtVerifyDetails: JTextArea

    init {
        defaultCloseOperation = EXIT_ON_CLOSE
        minimumSize = Dimension(980, 540)
        preferredSize = Dimension(1080, 580)
        layout = BorderLayout()
        contentPane.background = bgMain

        add(createHeaderPanel(), BorderLayout.NORTH)
        add(createColumnsPanel(), BorderLayout.CENTER)

        pack()
        setLocationRelativeTo(null)
    }

    private fun createHeaderPanel(): JPanel {
        return JPanel(BorderLayout()).apply {
            background = bgCard
            border = CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, borderGray),
                EmptyBorder(18, 28, 18, 28)
            )
            val title = JLabel("Digital Signature Algorithm").apply {
                font = Font("Segoe UI", Font.BOLD, 24)
                foreground = accentMagenta
            }
            add(title, BorderLayout.WEST)
        }
    }

    private fun createColumnsPanel(): JPanel {
        return JPanel(GridBagLayout()).apply {
            background = bgMain
            border = EmptyBorder(20, 24, 24, 24)

            val gbc = GridBagConstraints().apply {
                fill = GridBagConstraints.BOTH
                gridy = 0
                weighty = 1.0
            }

            // 1. stĺpec: RSA Key generator
            gbc.gridx = 0
            gbc.weightx = 0.27
            gbc.insets = Insets(0, 0, 0, 14)
            add(createKeyGeneratorPanel(), gbc)

            // 2. stĺpec: Signature + metadata (širší stredový blok)
            gbc.gridx = 1
            gbc.weightx = 0.46
            gbc.insets = Insets(0, 0, 0, 14)
            add(createSignaturePanel(), gbc)

            // 3. stĺpec: Verification
            gbc.gridx = 2
            gbc.weightx = 0.27
            gbc.insets = Insets(0, 0, 0, 0)
            add(createVerificationPanel(), gbc)
        }
    }

    // ==================== 1. RSA KEY GENERATOR ====================

    private fun createKeyGeneratorPanel(): JPanel {
        val card = createSectionCard("RSA Key generator")

        btnKeyOutPath = createActionButton("output path", "Klikni pre výber priečinka").apply {
            addActionListener { chooseKeyOutputDirectory() }
        }

        val btnGenerate = createActionButton("generate", isPrimary = true).apply {
            addActionListener { handleGenerateKeys() }
        }

        lblKeyGenStatus = createStatusLabel("Vyber priečinok pre export .priv a .pub")

        val content = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            background = bgCard
            add(Box.createVerticalGlue())
            add(btnKeyOutPath)
            add(Box.createVerticalStrut(14))
            add(btnGenerate)
            add(Box.createVerticalStrut(16))
            add(lblKeyGenStatus)
            add(Box.createVerticalGlue())
        }

        card.add(content, BorderLayout.CENTER)
        return card
    }

    // ==================== 2. SIGNATURE ====================

    private fun createSignaturePanel(): JPanel {
        val card = createSectionCard("Signature")

        btnFileToSign = createActionButton("File to sign", "Vyber ľubovoľný dokument").apply {
            addActionListener { chooseDocumentToSign() }
        }

        txtMetadata = JTextArea("Žiadny súbor nie je načítaný.\n\nPo výbere dokumentu sa tu zobrazí:\n• Názov a cesta\n• Typ (prípona) a veľkosť\n• Dátum vytvorenia a úpravy").apply {
            isEditable = false
            lineWrap = true
            wrapStyleWord = true
            font = Font("Consolas", Font.PLAIN, 12)
            foreground = textDark
            background = bgControl
            border = EmptyBorder(12, 12, 12, 12)
        }

        val metadataScroll = JScrollPane(txtMetadata).apply {
            border = LineBorder(borderGray, 1)
            verticalScrollBarPolicy = ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
        }

        btnKeyForSign = createActionButton("key for sign", "Vyber súbor key.priv").apply {
            addActionListener { choosePrivateKeyFile() }
        }

        val btnSign = createActionButton("sign", "Vytvoriť .zip s podpisom", isPrimary = true).apply {
            addActionListener { handleSignFile() }
        }

        lblSignStatus = createStatusLabel("Pripravené na podpis")

        val rightControls = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            background = bgCard
            add(btnKeyForSign)
            add(Box.createVerticalStrut(12))
            add(btnSign)
            add(Box.createVerticalStrut(12))
            add(lblSignStatus)
            add(Box.createVerticalGlue())
        }

        val bottomSplit = JPanel(GridBagLayout()).apply {
            background = bgCard
            val gbc = GridBagConstraints().apply {
                fill = GridBagConstraints.BOTH
                gridy = 0
                weighty = 1.0
            }
            gbc.gridx = 0
            gbc.weightx = 0.62
            gbc.insets = Insets(0, 0, 0, 12)
            add(metadataScroll, gbc)

            gbc.gridx = 1
            gbc.weightx = 0.38
            gbc.insets = Insets(0, 0, 0, 0)
            add(rightControls, gbc)
        }

        val body = JPanel(BorderLayout(0, 14)).apply {
            background = bgCard
            add(btnFileToSign, BorderLayout.NORTH)
            add(bottomSplit, BorderLayout.CENTER)
        }

        card.add(body, BorderLayout.CENTER)
        return card
    }

    // ==================== 3. VERIFICATION ====================

    private fun createVerificationPanel(): JPanel {
        val card = createSectionCard("Verification")

        btnFileToVerify = createActionButton("file to verify", "Vyber podpísaný .zip").apply {
            addActionListener { chooseZipToVerify() }
        }

        btnPublicKeyFile = createActionButton("public key file", "Vyber súbor key.pub").apply {
            addActionListener { choosePublicKeyFile() }
        }

        val btnVerify = createActionButton("verify", isPrimary = true).apply {
            addActionListener { handleVerifySignature() }
        }

        lblVerifyResult = JLabel("Čaká na overenie", SwingConstants.CENTER).apply {
            isOpaque = true
            background = bgControl
            foreground = textMuted
            font = Font("Segoe UI", Font.BOLD, 13)
            border = CompoundBorder(LineBorder(borderGray, 1), EmptyBorder(12, 10, 12, 10))
            alignmentX = Component.CENTER_ALIGNMENT
            maximumSize = Dimension(Int.MAX_VALUE, 48)
        }

        txtVerifyDetails = JTextArea("").apply {
            isEditable = false
            lineWrap = true
            wrapStyleWord = true
            font = Font("Consolas", Font.PLAIN, 11)
            foreground = textMuted
            background = bgCard
            border = EmptyBorder(6, 4, 0, 4)
        }

        val content = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            background = bgCard
            add(btnFileToVerify)
            add(Box.createVerticalStrut(12))
            add(btnPublicKeyFile)
            add(Box.createVerticalStrut(14))
            add(btnVerify)
            add(Box.createVerticalStrut(18))
            add(lblVerifyResult)
            add(Box.createVerticalStrut(8))
            add(txtVerifyDetails)
            add(Box.createVerticalGlue())
        }

        card.add(content, BorderLayout.CENTER)
        return card
    }

    // ==================== AKCIE & DIALÓGY ====================

    private fun chooseKeyOutputDirectory() {
        val chooser = JFileChooser().apply {
            dialogTitle = "Vyber priečinok pre export kľúčov"
            fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
        }
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            keyGenOutputDir = chooser.selectedFile.absolutePath
            updateButtonText(btnKeyOutPath, "output path", chooser.selectedFile.name)
            lblKeyGenStatus.text = "Cieľ: ${chooser.selectedFile.name}"
        }
    }

    private fun handleGenerateKeys() {
        if (keyGenOutputDir.isBlank()) {
            JOptionPane.showMessageDialog(this, "Najprv vyber výstupný priečinok.", "Chýba cesta", JOptionPane.WARNING_MESSAGE)
            return
        }
        dsa.outputFilePath = keyGenOutputDir
        if (dsa.exportKeys()) {
            val exportedFolder = File(dsa.keyFilePath).name
            lblKeyGenStatus.text = "Exportované do: $exportedFolder"

            // Automatické predvyplnenie privátneho kľúča pre okamžité testovanie podpisu
            val generatedPriv = Path(dsa.keyFilePath, "key.priv").toFile()
            if (generatedPriv.exists()) {
                signPrivKeyPath = generatedPriv.absolutePath
                updateButtonText(btnKeyForSign, "key for sign", "${generatedPriv.name} (nový)")
            }
        } else {
            lblKeyGenStatus.text = "Chyba pri generovaní kľúčov."
        }
    }

    private fun chooseDocumentToSign() {
        val chooser = JFileChooser().apply {
            dialogTitle = "Vyber súbor na podpísanie"
            fileSelectionMode = JFileChooser.FILES_ONLY
        }
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            dsa.inputFilePath = chooser.selectedFile.absolutePath
            if (dsa.loadFile() && dsa.fileMetadata != null) {
                val meta = dsa.fileMetadata!!
                updateButtonText(btnFileToSign, "File to sign", meta.name)
                txtMetadata.text = buildString {
                    appendLine("Názov:     ${meta.name}")
                    appendLine("Typ:       ${meta.type}")
                    appendLine("Veľkosť:   ${formatBytes(meta.sizeBytes)} (${meta.sizeBytes} B)")
                    appendLine("Vytvorené: ${meta.createdAt}")
                    appendLine("Upravené:  ${meta.modifiedAt}")
                    appendLine("Cesta:     ${meta.path}")
                }
                lblSignStatus.text = "Súbor načítaný"
            } else {
                lblSignStatus.text = "Súbor sa nepodarilo načítať"
            }
        }
    }

    private fun choosePrivateKeyFile() {
        val chooser = JFileChooser().apply {
            dialogTitle = "Vyber privátny kľúč (.priv)"
            fileFilter = FileNameExtensionFilter("Private Key (*.priv)", "priv")
        }
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            signPrivKeyPath = chooser.selectedFile.absolutePath
            updateButtonText(btnKeyForSign, "key for sign", chooser.selectedFile.name)
        }
    }

    private fun handleSignFile() {
        val sourceFile = dsa.file
        if (sourceFile == null) {
            JOptionPane.showMessageDialog(this, "Najprv vyber dokument na podpísanie.", "Chýba súbor", JOptionPane.WARNING_MESSAGE)
            return
        }
        if (signPrivKeyPath.isBlank()) {
            JOptionPane.showMessageDialog(this, "Vyber privátny kľúč (.priv).", "Chýba kľúč", JOptionPane.WARNING_MESSAGE)
            return
        }

        val saveChooser = JFileChooser().apply {
            dialogTitle = "Uložiť podpísaný archív (.zip)"
            selectedFile = File("${sourceFile.name}.zip")
            fileFilter = FileNameExtensionFilter("ZIP Archív (*.zip)", "zip")
        }

        if (saveChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            var chosenZip = saveChooser.selectedFile
            if (!chosenZip.name.endsWith(".zip", ignoreCase = true)) {
                chosenZip = File(chosenZip.parentFile, "${chosenZip.name}.zip")
            }

            dsa.keyFilePath = signPrivKeyPath
            dsa.outputFilePath = chosenZip.absolutePath

            if (dsa.signHereHereAndHere()) {
                lblSignStatus.text = "Uložené: ${chosenZip.name}"
                txtMetadata.append("\nSHA3-512:\n${dsa.fileHash}")
            } else {
                lblSignStatus.text = "Podpisovanie zlyhalo!"
            }
        }
    }

    private fun chooseZipToVerify() {
        val chooser = JFileChooser().apply {
            dialogTitle = "Vyber podpísaný archív (.zip)"
            fileFilter = FileNameExtensionFilter("ZIP Archív (*.zip)", "zip")
        }
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            verifyZipPath = chooser.selectedFile.absolutePath
            updateButtonText(btnFileToVerify, "file to verify", chooser.selectedFile.name)
        }
    }

    private fun choosePublicKeyFile() {
        val chooser = JFileChooser().apply {
            dialogTitle = "Vyber verejný kľúč (.pub)"
            fileFilter = FileNameExtensionFilter("Public Key (*.pub)", "pub")
        }
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            verifyPubKeyPath = chooser.selectedFile.absolutePath
            updateButtonText(btnPublicKeyFile, "public key file", chooser.selectedFile.name)
        }
    }

    private fun handleVerifySignature() {
        if (verifyZipPath.isBlank() || verifyPubKeyPath.isBlank()) {
            JOptionPane.showMessageDialog(
                this,
                "Vyber podpísaný .zip archív aj verejný kľúč (.pub).",
                "Chýbajúce vstupy",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }

        val isAuthentic = dsa.verifySignature(verifyZipPath, verifyPubKeyPath)
        if (isAuthentic) {
            lblVerifyResult.text = "PRAVÝ DOKUMENT (Podpis je platný)"
            lblVerifyResult.background = Color(220, 245, 228)
            lblVerifyResult.foreground = Color(22, 115, 55)
            lblVerifyResult.border = CompoundBorder(LineBorder(Color(110, 195, 135), 1), EmptyBorder(12, 10, 12, 10))
            txtVerifyDetails.text = "SHA3-512:\n${dsa.fileHash}"
        } else {
            lblVerifyResult.text = "UPRAVENÝ DOKUMENT / NEPLATNÝ PODPIS"
            lblVerifyResult.background = Color(252, 226, 226)
            lblVerifyResult.foreground = Color(165, 30, 30)
            lblVerifyResult.border = CompoundBorder(LineBorder(Color(225, 125, 125), 1), EmptyBorder(12, 10, 12, 10))
            txtVerifyDetails.text = "Dokument bol zmenený, podpis je poškodený alebo nesedí verejný kľúč."
        }
    }

    // ==================== UI HELPERY ====================

    private fun createSectionCard(titleText: String): JPanel {
        return JPanel(BorderLayout(0, 14)).apply {
            background = bgCard
            border = CompoundBorder(LineBorder(borderGray, 1), EmptyBorder(16, 18, 18, 18))

            val header = JLabel(titleText, SwingConstants.CENTER).apply {
                font = Font("Segoe UI", Font.BOLD, 16)
                foreground = textDark
            }
            add(header, BorderLayout.NORTH)
        }
    }

    private fun createActionButton(title: String, subtitle: String? = null, isPrimary: Boolean = false): JButton {
        val baseBg = if (isPrimary) Color(212, 216, 226) else bgControl
        return JButton().apply {
            background = baseBg
            foreground = textDark
            isFocusPainted = false
            cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            alignmentX = Component.CENTER_ALIGNMENT
            maximumSize = Dimension(Int.MAX_VALUE, if (subtitle != null) 56 else 44)
            preferredSize = Dimension(220, if (subtitle != null) 56 else 44)
            border = CompoundBorder(LineBorder(borderGray, 1), EmptyBorder(8, 12, 8, 12))
            updateButtonText(this, title, subtitle)

            addMouseListener(object : MouseAdapter() {
                override fun mouseEntered(e: MouseEvent?) {
                    background = bgControlHover
                }

                override fun mouseExited(e: MouseEvent?) {
                    background = baseBg
                }
            })
        }
    }

    private fun updateButtonText(button: JButton, title: String, subtitle: String?) {
        button.text = if (subtitle.isNullOrBlank()) {
            "<html><center><b>$title</b></center></html>"
        } else {
            "<html><center><b>$title</b><br><font size='2' color='#555863'>$subtitle</font></center></html>"
        }
    }

    private fun createStatusLabel(initialText: String): JLabel {
        return JLabel(initialText, SwingConstants.CENTER).apply {
            font = Font("Segoe UI", Font.PLAIN, 12)
            foreground = textMuted
            alignmentX = Component.CENTER_ALIGNMENT
            maximumSize = Dimension(Int.MAX_VALUE, 24)
        }
    }

    private fun formatBytes(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "%.2f KB".format(bytes / 1024.0)
            bytes < 1024L * 1024 * 1024 -> "%.2f MB".format(bytes / (1024.0 * 1024))
            else -> "%.2f GB".format(bytes / (1024.0 * 1024 * 1024))
        }
    }
}