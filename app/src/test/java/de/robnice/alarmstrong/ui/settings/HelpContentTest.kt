package de.robnice.alarmstrong.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Locale

class HelpContentTest {

    private val root = File("src/main/assets/help")
    private fun blocks(language: String) = HelpContent.parse(File(root, "$language/help.md").readText())

    /** What has to be the same in every language: kind and order of the blocks, and the pictures. */
    private fun outline(language: String) = blocks(language).map { block ->
        if (block is HelpBlock.Picture) block.file else block::class.simpleName
    }

    @Test
    fun everyTranslationHasTheStructureOfTheEnglishHelp() {
        val languages = root.list().orEmpty().sorted()
        assertTrue("en" in languages)
        languages.forEach { assertEquals(it, outline("en"), outline(it)) }
    }

    @Test
    fun picturesAreCompleteWhereALanguageHasItsOwn() {
        // Also the pictures of chapters that are commented out: they stay ready for later
        val pictures = Regex("""!\[.*]\((.+)\)""").findAll(File(root, "en/help.md").readText())
            .map { it.groupValues[1] }.sorted().toList()
        root.listFiles().orEmpty().forEach { folder ->
            val own = folder.list().orEmpty().filter { it.endsWith(".webp") }.sorted()
            if (own.isNotEmpty() || folder.name == "en") assertEquals(folder.name, pictures, own)
        }
    }

    @Test
    fun everyAppLanguageHasHelp() {
        val languages = File("src/main/res").list().orEmpty()
            .filter { it.startsWith("values-") && File("src/main/res/$it/strings.xml").exists() }
            .map { it.removePrefix("values-").replace("-r", "-") }
        assertEquals((languages + "en").sorted(), root.list().orEmpty().sorted())
    }

    @Test
    fun leavesOutComments() {
        val help = HelpContent.parse("## One\n\n<!-- note\n## Hidden\n\n- hidden\n-->\n\n## Two")
        assertEquals(listOf(HelpBlock.Chapter("One"), HelpBlock.Chapter("Two")), help)
    }

    @Test
    fun choosesTheFolderOfTheLanguage() {
        val available = listOf("en", "de", "pt", "pt-BR")
        fun folder(tag: String) = HelpContent.languageFolder(available, Locale.forLanguageTag(tag))
        assertEquals("de", folder("de-AT"))
        assertEquals("pt-BR", folder("pt-BR"))
        assertEquals("pt", folder("pt-PT"))
        assertEquals("en", folder("cs-CZ"))
    }
}
