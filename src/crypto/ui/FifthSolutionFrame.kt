package crypto.ui

import crypto.algorithms.FifthSolution
import java.awt.*
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.io.File
import javax.swing.*
import javax.swing.border.EmptyBorder
import kotlin.io.path.Path

class FifthSolutionFrame : JFrame("AP3KR — Digital Signature Algorithm") {

    private val dsa = FifthSolution()

    // Selected paths for each section
    private var keyGenOutputDir: String = ""
    private var signPrivKeyPath: String = ""
    private var verifyZipPath: String = ""
    private var verifyPubKeyPath: String = ""

    // Color palette matching the RSA interface
    private val bgWindow = Color.WHITE
    private val cardGray = Color(228, 230, 234)
    private val rsaPurple = Color(142, 36, 242)
    private val colorMenuPurple = Color(184, 134, 234)
    private val keySectorAmber = Color(242, 169, 0)
    private val mintTurquoise = Color(115, 242, 212)
    private val skyCyan = Color(52, 182, 245)
    private val electricIndigo = Color(86, 62, 232)
    private val royalCobalt = Color(28, 78, 235)
    private val vermilionRed = Color(228, 52, 14)
    private val orchidPurple = Color(186, 92, 238)
    private val softLavender = Color(168, 114, 238)
    private val emeraldValid = Color(24, 178, 96)

    private val inkDark = Color(18, 20, 24)
    private val inkMuted = Color(75, 80, 90)

    private val defaultMetadataPlaceholder =
        "NO FILE LOADED.\n\nSelect a document to display:\n• File name and path\n• Type (extension) and size\n• Creation and modification dates"

    // UI components
    private lateinit var backBtn: RoundedButton

    private lateinit var btnKeyOutPath: RoundedButton
    private lateinit var btnGenerate: RoundedButton
    private lateinit var lblKeyGenStatus: JLabel

    private lateinit var btnFileToSign: RoundedButton
    private lateinit var btnKeyForSign: RoundedButton
    private lateinit var btnSign: RoundedButton
    private lateinit var txtMetadata: JTextArea
    private lateinit var lblSignStatus: JLabel

    private lateinit var btnFileToVerify: RoundedButton
    private lateinit var btnPublicKeyFile: RoundedButton
    private lateinit var btnVerify: RoundedButton
    private lateinit var lblVerifyResult: RoundedLabel
    private lateinit var txtVerifyDetails: JTextArea

    init {
        defaultCloseOperation = EXIT_ON_CLOSE
        minimumSize = Dimension(1060, 600)
        preferredSize = Dimension(1180, 650)
        layout = BorderLayout()
        contentPane.background = bgWindow

        add(createHeaderPanel(), BorderLayout.NORTH)
        add(createColumnsPanel(), BorderLayout.CENTER)

        pack()
        setLocationRelativeTo(null)
    }

    private fun createHeaderPanel(): JPanel {
        return JPanel(BorderLayout()).apply {
            background = bgWindow
            border = EmptyBorder(18, 28, 8, 28)

            val titleStack = JPanel().apply {
                layout = BoxLayout(this, BoxLayout.Y_AXIS)
                background = bgWindow

                val title = JLabel("DSA").apply {
                    font = Font("Consolas", Font.BOLD, 36)
                    foreground = rsaPurple
                    alignmentX = LEFT_ALIGNMENT
                }
                val subtitle = JLabel("DIGITAL SIGNATURE ALGORITHM").apply {
                    font = Font("Consolas", Font.BOLD, 19)
                    foreground = inkDark
                    alignmentX = LEFT_ALIGNMENT
                }
                add(title)
                add(Box.createVerticalStrut(2))
                add(subtitle)
            }

            backBtn = RoundedButton(16, colorMenuPurple, darkText = false).apply {
                text = "Menu"
                font = Font("Consolas", Font.BOLD, 17)
                foreground = Color.decode("#E3E3E3")
                preferredSize = Dimension(126, 44)
                minimumSize = Dimension(126, 44)
                maximumSize = Dimension(126, 44)

                addActionListener {
                    val welcomeFrame = WelcomeFrame()
                    welcomeFrame.isVisible = true
                    dispose()
                }
            }

            val rightWrapper = JPanel(FlowLayout(FlowLayout.RIGHT, 0, 6)).apply {
                background = bgWindow
                add(backBtn)
            }

            add(titleStack, BorderLayout.WEST)
            add(rightWrapper, BorderLayout.EAST)
        }
    }

    private fun createColumnsPanel(): JPanel {
        return JPanel(GridBagLayout()).apply {
            background = bgWindow
            border = EmptyBorder(14, 24, 24, 24)

            val gbc = GridBagConstraints().apply {
                fill = GridBagConstraints.BOTH
                gridy = 0
                weighty = 1.0
            }

            // Column 1: KEY SECTOR (26%)
            gbc.gridx = 0
            gbc.weightx = 0.26
            gbc.insets = Insets(0, 0, 0, 16)
            add(createKeyGeneratorPanel().lockGridSize(), gbc)

            // Column 2: SIGNATURE + metadata (48%)
            gbc.gridx = 1
            gbc.weightx = 0.48
            gbc.insets = Insets(0, 0, 0, 16)
            add(createSignaturePanel().lockGridSize(), gbc)

            // Column 3: VERIFICATION (26%)
            gbc.gridx = 2
            gbc.weightx = 0.26
            gbc.insets = Insets(0, 0, 0, 0)
            add(createVerificationPanel().lockGridSize(), gbc)
        }
    }

    // ==================== 1. KEY SECTOR (RSA KEY GENERATOR) ====================

    private fun createKeyGeneratorPanel(): JPanel {
        val card = createSectionCard("KEY SECTOR", keySectorAmber, inkDark)

        btnKeyOutPath = createActionButton(
            title = "OUTPUT PATH",
            subtitle = "Click to choose folder",
            bgColor = Color.WHITE,
            darkText = true
        ).apply {
            addActionListener { chooseKeyOutputDirectory() }
        }

        btnGenerate = createActionButton(
            title = "GENERATE KEYS",
            bgColor = mintTurquoise,
            darkText = true
        ).apply {
            addActionListener { handleGenerateKeys() }
        }

        lblKeyGenStatus = createStatusLabel("Select folder for .priv and .pub", inkDark)

        val content = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            isOpaque = false
            add(Box.createVerticalGlue())
            add(btnKeyOutPath)
            add(Box.createVerticalStrut(16))
            add(btnGenerate)
            add(Box.createVerticalStrut(18))
            add(lblKeyGenStatus)
            add(Box.createVerticalGlue())
        }

        card.add(content, BorderLayout.CENTER)
        return card
    }

    // ==================== 2. SIGNATURE ====================

    private fun createSignaturePanel(): JPanel {
        val card = createSectionCard("SIGNATURE", cardGray, inkDark)

        btnFileToSign = createActionButton(
            title = "FILE TO SIGN",
            subtitle = "Select any document",
            bgColor = skyCyan,
            darkText = false
        ).apply {
            addActionListener { chooseDocumentToSign() }
        }

        txtMetadata = JTextArea(defaultMetadataPlaceholder).apply {
            isEditable = false
            lineWrap = true
            wrapStyleWord = false
            font = Font("Consolas", Font.PLAIN, 14)
            foreground = Color.WHITE
            background = electricIndigo
            caretColor = Color.WHITE
            border = EmptyBorder(12, 14, 12, 14)
        }

        val metadataBox = RoundedPanel(18, electricIndigo).apply {
            layout = BorderLayout()
            border = EmptyBorder(4, 4, 4, 4)
            lockGridSize()

            val metadataScroll = JScrollPane(txtMetadata).apply {
                border = null
                background = electricIndigo
                viewport.background = electricIndigo
                horizontalScrollBarPolicy = ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
                verticalScrollBarPolicy = ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
            }
            add(metadataScroll, BorderLayout.CENTER)
        }

        btnKeyForSign = createActionButton(
            title = "KEY FOR SIGN",
            subtitle = "Select key.priv file",
            bgColor = orchidPurple,
            darkText = false
        ).apply {
            addActionListener { choosePrivateKeyFile() }
        }

        btnSign = createActionButton(
            title = "SIGN",
            subtitle = "Create signed .zip",
            bgColor = royalCobalt,
            darkText = false
        ).apply {
            addActionListener { handleSignFile() }
        }

        lblSignStatus = createStatusLabel("Ready to sign", inkMuted)

        val rightControls = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            isOpaque = false
            add(btnKeyForSign)
            add(Box.createVerticalStrut(12))
            add(btnSign)
            add(Box.createVerticalStrut(12))
            add(lblSignStatus)
            add(Box.createVerticalGlue())
            lockGridSize()
        }

        val bottomSplit = JPanel(GridBagLayout()).apply {
            isOpaque = false
            val gbc = GridBagConstraints().apply {
                fill = GridBagConstraints.BOTH
                gridy = 0
                weighty = 1.0
            }
            gbc.gridx = 0
            gbc.weightx = 0.62
            gbc.insets = Insets(0, 0, 0, 12)
            add(metadataBox, gbc)

            gbc.gridx = 1
            gbc.weightx = 0.38
            gbc.insets = Insets(0, 0, 0, 0)
            add(rightControls, gbc)
        }

        val body = JPanel(BorderLayout(0, 14)).apply {
            isOpaque = false
            add(btnFileToSign, BorderLayout.NORTH)
            add(bottomSplit, BorderLayout.CENTER)
        }

        card.add(body, BorderLayout.CENTER)
        return card
    }

    // ==================== 3. VERIFICATION ====================

    private fun createVerificationPanel(): JPanel {
        val card = createSectionCard("VERIFICATION", cardGray, inkDark)

        btnFileToVerify = createActionButton(
            title = "FILE TO VERIFY",
            subtitle = "Select signed .zip",
            bgColor = skyCyan,
            darkText = false
        ).apply {
            addActionListener { chooseZipToVerify() }
        }

        btnPublicKeyFile = createActionButton(
            title = "PUBLIC KEY FILE",
            subtitle = "Select key.pub file",
            bgColor = softLavender,
            darkText = false
        ).apply {
            addActionListener { choosePublicKeyFile() }
        }

        btnVerify = createActionButton(
            title = "VERIFY",
            bgColor = vermilionRed,
            darkText = false
        ).apply {
            addActionListener { handleVerifySignature() }
        }

        lblVerifyResult = RoundedLabel("AWAITING VERIFICATION", 14, Color.WHITE, inkMuted).apply {
            font = Font("Consolas", Font.BOLD, 14)
            border = EmptyBorder(12, 8, 12, 8)
            alignmentX = CENTER_ALIGNMENT
            minimumSize = Dimension(0, 54)
            preferredSize = Dimension(0, 54)
            maximumSize = Dimension(Int.MAX_VALUE, 54)
        }

        txtVerifyDetails = JTextArea("").apply {
            isEditable = false
            lineWrap = true
            wrapStyleWord = false
            font = Font("Consolas", Font.PLAIN, 13)
            foreground = inkDark
            background = cardGray
            border = EmptyBorder(6, 4, 4, 4)
        }

        val detailsScroll = JScrollPane(txtVerifyDetails).apply {
            border = null
            background = cardGray
            viewport.background = cardGray
            horizontalScrollBarPolicy = ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
            verticalScrollBarPolicy = ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
            alignmentX = CENTER_ALIGNMENT
            minimumSize = Dimension(0, 60)
            preferredSize = Dimension(0, 120)
            maximumSize = Dimension(Int.MAX_VALUE, 170)
        }

        val content = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.Y_AXIS)
            isOpaque = false
            add(btnFileToVerify)
            add(Box.createVerticalStrut(12))
            add(btnPublicKeyFile)
            add(Box.createVerticalStrut(14))
            add(btnVerify)
            add(Box.createVerticalStrut(16))
            add(lblVerifyResult)
            add(Box.createVerticalStrut(8))
            add(detailsScroll)
            add(Box.createVerticalGlue())
        }

        card.add(content, BorderLayout.CENTER)
        return card
    }

    // ==================== ACTIONS & DIALOGS ====================

    private fun openNativeFileDialog(
        title: String,
        mode: Int = FileDialog.LOAD,
        defaultFile: String? = null
    ): File? {
        val dialog = FileDialog(this, title, mode).apply {
            if (defaultFile != null) {
                file = defaultFile
            }
            isVisible = true
        }
        val dir = dialog.directory
        val name = dialog.file
        return if (dir != null && name != null) File(dir, name) else null
    }

    private fun chooseKeyOutputDirectory() {
        val selected = openNativeFileDialog(
            title = "Select target folder for keys (click Save)",
            mode = FileDialog.SAVE,
            defaultFile = "key.priv"
        ) ?: return

        val targetDir = selected.parentFile ?: return
        keyGenOutputDir = targetDir.absolutePath
        btnKeyOutPath.updateLabels("OUTPUT PATH", targetDir.name)
        lblKeyGenStatus.text = "Target: ${targetDir.name}"
    }

    private fun handleGenerateKeys() {
        if (keyGenOutputDir.isBlank()) {
            JOptionPane.showMessageDialog(
                this,
                "Please select an output folder first.",
                "Missing Path",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }

        dsa.outputFilePath = keyGenOutputDir
        runAsync(
            statusLabel = lblKeyGenStatus,
            busyText = "Generating RSA keys...",
            task = { dsa.exportKeys() }
        ) { success ->
            if (success) {
                val exportedFolder = File(dsa.keyFilePath).name
                lblKeyGenStatus.text = "Exported: $exportedFolder"

                val generatedPriv = Path(dsa.keyFilePath, "key.priv").toFile()
                if (generatedPriv.exists()) {
                    signPrivKeyPath = generatedPriv.absolutePath
                    btnKeyForSign.updateLabels("KEY FOR SIGN", "${generatedPriv.name} (new)")
                }
            } else {
                lblKeyGenStatus.text = "Error generating keys."
            }
        }
    }

    private fun chooseDocumentToSign() {
        val selected = openNativeFileDialog("Select file to sign") ?: return
        dsa.inputFilePath = selected.absolutePath
        if (dsa.loadFile() && dsa.fileMetadata != null) {
            val meta = dsa.fileMetadata!!
            btnFileToSign.updateLabels("FILE TO SIGN", meta.name)
            renderMetadata(meta)
            lblSignStatus.text = "File loaded"
        } else {
            btnFileToSign.updateLabels("FILE TO SIGN", "Select any document")
            txtMetadata.text = defaultMetadataPlaceholder
            lblSignStatus.text = "Failed to load file"
        }
    }

    private fun choosePrivateKeyFile() {
        val selected = openNativeFileDialog("Select private key (.priv)", defaultFile = "*.priv") ?: return
        signPrivKeyPath = selected.absolutePath
        btnKeyForSign.updateLabels("KEY FOR SIGN", selected.name)
    }

    private fun handleSignFile() {
        val sourceFile = dsa.file
        if (sourceFile == null) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a document to sign first.",
                "Missing File",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }
        if (signPrivKeyPath.isBlank()) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a private key (.priv).",
                "Missing Key",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }

        var chosenZip = openNativeFileDialog(
            title = "Save signed archive (.zip)",
            mode = FileDialog.SAVE,
            defaultFile = "${sourceFile.name}.zip"
        ) ?: return

        if (!chosenZip.name.endsWith(".zip", ignoreCase = true)) {
            chosenZip = File(chosenZip.parentFile, "${chosenZip.name}.zip")
        }

        dsa.keyFilePath = signPrivKeyPath
        dsa.outputFilePath = chosenZip.absolutePath
        val targetZipName = chosenZip.name

        runAsync(
            statusLabel = lblSignStatus,
            busyText = "Hashing and signing...",
            task = { dsa.signHereHereAndHere() }
        ) { success ->
            if (success) {
                lblSignStatus.text = "Saved: $targetZipName"
                dsa.fileMetadata?.let { renderMetadata(it, dsa.fileHash) }
            } else {
                lblSignStatus.text = "Signing failed!"
            }
        }
    }

    private fun chooseZipToVerify() {
        val selected = openNativeFileDialog("Select signed archive (.zip)", defaultFile = "*.zip") ?: return
        verifyZipPath = selected.absolutePath
        btnFileToVerify.updateLabels("FILE TO VERIFY", selected.name)
        resetVerificationResult()
    }

    private fun choosePublicKeyFile() {
        val selected = openNativeFileDialog("Select public key (.pub)", defaultFile = "*.pub") ?: return
        verifyPubKeyPath = selected.absolutePath
        btnPublicKeyFile.updateLabels("PUBLIC KEY FILE", selected.name)
        resetVerificationResult()
    }

    private fun handleVerifySignature() {
        if (verifyZipPath.isBlank() || verifyPubKeyPath.isBlank()) {
            JOptionPane.showMessageDialog(
                this,
                "Please select both a signed .zip archive and a public key (.pub).",
                "Missing Inputs",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }

        lblVerifyResult.setState("VERIFYING SIGNATURE...", Color.WHITE, inkMuted)
        txtVerifyDetails.text = ""

        setControlsEnabled(false)
        Thread {
            val isAuthentic = dsa.verifySignature(verifyZipPath, verifyPubKeyPath)
            SwingUtilities.invokeLater {
                setControlsEnabled(true)
                if (isAuthentic) {
                    lblVerifyResult.setState("AUTHENTIC DOCUMENT (VALID)", emeraldValid, Color.WHITE)
                    txtVerifyDetails.text = "SHA3-512:\n${dsa.fileHash}"
                    txtVerifyDetails.caretPosition = 0
                } else {
                    lblVerifyResult.setState("MODIFIED / INVALID SIGNATURE", vermilionRed, Color.WHITE)
                    txtVerifyDetails.text = "The document has been altered, the signature is corrupted, or the public key does not match."
                    txtVerifyDetails.caretPosition = 0
                }
            }
        }.start()
    }

    // ==================== UI & ASYNC HELPERS ====================

    private fun <T : JComponent> T.lockGridSize(): T = apply {
        minimumSize = Dimension(0, 0)
        preferredSize = Dimension(0, 0)
    }

    private fun runAsync(
        statusLabel: JLabel,
        busyText: String,
        task: () -> Boolean,
        onComplete: (Boolean) -> Unit
    ) {
        statusLabel.text = busyText
        setControlsEnabled(false)
        Thread {
            val result = task()
            SwingUtilities.invokeLater {
                setControlsEnabled(true)
                onComplete(result)
            }
        }.start()
    }

    private fun setControlsEnabled(enabled: Boolean) {
        listOf(
            backBtn,
            btnKeyOutPath,
            btnGenerate,
            btnFileToSign,
            btnKeyForSign,
            btnSign,
            btnFileToVerify,
            btnPublicKeyFile,
            btnVerify
        ).forEach { it.isEnabled = enabled }
    }

    private fun resetVerificationResult() {
        lblVerifyResult.setState("AWAITING VERIFICATION", Color.WHITE, inkMuted)
        txtVerifyDetails.text = ""
    }

    private fun renderMetadata(meta: FifthSolution.FileMetadata, hash: String? = null) {
        txtMetadata.text = buildString {
            appendLine("Name:      ${meta.name}")
            appendLine("Type:      ${meta.type}")
            appendLine("Size:      ${formatBytes(meta.sizeBytes)} (${meta.sizeBytes} B)")
            appendLine("Created:   ${meta.createdAt}")
            appendLine("Modified:  ${meta.modifiedAt}")
            append("Path:      ${meta.path}")
            if (!hash.isNullOrBlank()) {
                append("\n\nSHA3-512:\n$hash")
            }
        }
        txtMetadata.caretPosition = 0
    }

    private fun createSectionCard(titleText: String, cardBg: Color, titleColor: Color): RoundedPanel {
        return RoundedPanel(22, cardBg).apply {
            layout = BorderLayout(0, 14)
            border = EmptyBorder(18, 18, 18, 18)

            val header = JLabel(titleText, SwingConstants.CENTER).apply {
                font = Font("Consolas", Font.BOLD, 21)
                foreground = titleColor
            }
            add(header, BorderLayout.NORTH)
        }
    }

    private fun createActionButton(
        title: String,
        subtitle: String? = null,
        bgColor: Color,
        darkText: Boolean
    ): RoundedButton {
        val height = if (subtitle != null) 64 else 52
        return RoundedButton(16, bgColor, darkText).apply {
            alignmentX = CENTER_ALIGNMENT
            minimumSize = Dimension(0, height)
            preferredSize = Dimension(0, height)
            maximumSize = Dimension(Int.MAX_VALUE, height)
            updateLabels(title, subtitle)
        }
    }

    private fun createStatusLabel(initialText: String, textColor: Color): JLabel {
        return JLabel(initialText, SwingConstants.CENTER).apply {
            font = Font("Consolas", Font.BOLD, 14)
            foreground = textColor
            alignmentX = CENTER_ALIGNMENT
            minimumSize = Dimension(0, 28)
            preferredSize = Dimension(0, 28)
            maximumSize = Dimension(Int.MAX_VALUE, 28)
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

    // ==================== CUSTOM ROUNDED COMPONENTS ====================

    private class RoundedPanel(
        private val radius: Int,
        private val fillColor: Color
    ) : JPanel() {
        init {
            isOpaque = false
        }

        override fun paintComponent(g: Graphics) {
            val g2 = g.create() as Graphics2D
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            g2.color = fillColor
            g2.fillRoundRect(0, 0, width, height, radius, radius)
            g2.dispose()
            super.paintComponent(g)
        }
    }

    private class RoundedLabel(
        initialText: String,
        private val radius: Int,
        private var fillColor: Color,
        textColor: Color
    ) : JLabel(initialText, CENTER) {
        init {
            isOpaque = false
            foreground = textColor
        }

        fun setState(newText: String, newBg: Color, newFg: Color) {
            text = newText
            fillColor = newBg
            foreground = newFg
            repaint()
        }

        override fun paintComponent(g: Graphics) {
            val g2 = g.create() as Graphics2D
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            g2.color = fillColor
            g2.fillRoundRect(0, 0, width, height, radius, radius)
            g2.dispose()
            super.paintComponent(g)
        }
    }

    private class RoundedButton(
        private val radius: Int,
        private val baseColor: Color,
        private val darkText: Boolean
    ) : JButton() {
        private var hovered = false

        init {
            isOpaque = false
            isContentAreaFilled = false
            isBorderPainted = false
            isFocusPainted = false
            cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            foreground = if (darkText) Color(18, 20, 24) else Color.WHITE
            border = EmptyBorder(8, 10, 8, 10)

            addMouseListener(object : MouseAdapter() {
                override fun mouseEntered(e: MouseEvent?) {
                    if (isEnabled) {
                        hovered = true
                        repaint()
                    }
                }

                override fun mouseExited(e: MouseEvent?) {
                    hovered = false
                    repaint()
                }
            })
        }

        fun updateLabels(title: String, subtitle: String?) {
            val titleHex = if (darkText) "#121418" else "#FFFFFF"
            val subHex = if (darkText) "#2E333D" else "#EEF3FF"
            text = if (subtitle.isNullOrBlank()) {
                "<html><center><span style='font-family:Consolas;font-size:13pt;color:$titleHex;'><b>$title</b></span></center></html>"
            } else {
                "<html><center><span style='font-family:Consolas;font-size:13pt;color:$titleHex;'><b>$title</b></span><br><span style='font-family:Consolas;font-size:10pt;color:$subHex;'>$subtitle</span></center></html>"
            }
        }

        override fun paintComponent(g: Graphics) {
            val g2 = g.create() as Graphics2D
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
            g2.color = when {
                !isEnabled -> Color(185, 190, 198)
                hovered -> adjustBrightness(baseColor, if (darkText) -16 else 18)
                else -> baseColor
            }
            g2.fillRoundRect(0, 0, width, height, radius, radius)
            g2.dispose()
            super.paintComponent(g)
        }

        private fun adjustBrightness(c: Color, delta: Int): Color {
            return Color(
                (c.red + delta).coerceIn(0, 255),
                (c.green + delta).coerceIn(0, 255),
                (c.blue + delta).coerceIn(0, 255)
            )
        }
    }
}

fun main() {
    try {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())
    } catch (_: Exception) {
    }
    SwingUtilities.invokeLater {
        FifthSolutionFrame().isVisible = true
    }
}