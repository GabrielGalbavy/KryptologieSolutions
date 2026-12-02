package crypto

import crypto.algorithms.*
import crypto.models.Solver
import crypto.ui.WelcomeFrame
import javax.swing.SwingUtilities

val availableSolutions = arrayOf(
    FirstSolution(), SecondSolution(), ThirdSolution(), FourthSolution(), FifthSolution()
)
val availableCiphers = availableSolutions.map { it.whoAmI() }.toTypedArray()

fun main() { // This is where the fun begins >>
    SwingUtilities.invokeLater {
        val window = WelcomeFrame(); window.isVisible = true
    }
    return
}