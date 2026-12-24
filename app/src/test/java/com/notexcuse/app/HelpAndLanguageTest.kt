package com.notexcuse.app

import com.notexcuse.app.core.AppLanguage
import com.notexcuse.app.core.HelpCenterData
import com.notexcuse.app.core.MotivationalQuotes
import com.notexcuse.app.core.ThirdPartyLicenses
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HelpAndLanguageTest {

    @Test
    fun `default language resolves to Bengali and English switches accurately`() {
        assertEquals(AppLanguage.BENGALI, AppLanguage.fromCode(null))
        assertEquals(AppLanguage.BENGALI, AppLanguage.fromCode(""))
        assertEquals(AppLanguage.BENGALI, AppLanguage.fromCode("bn"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("en"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("EN"))
    }

    @Test
    fun `motivational quotes match requested Bengali and English text`() {
        val bn = MotivationalQuotes.body(AppLanguage.BENGALI)
        val en = MotivationalQuotes.body(AppLanguage.ENGLISH)
        assertTrue(bn.contains("আমরা আপনার অ্যাপ ব্যবহারের সময় নিয়ন্ত্রণ করতে পারি"))
        assertTrue(bn.contains("নিজেকে নিয়ন্ত্রণ করুন, সময়কে কাজে লাগান, নিজের লক্ষ্যের দিকে এগিয়ে যান।"))
        assertTrue(en.contains("We can control your app usage, but controlling your mind is your responsibility."))
        assertTrue(en.contains("Control yourself, use your time wisely, and move closer to your goals."))
    }

    @Test
    fun `help center includes all 7 sections A through G with bilingual items`() {
        val codes = HelpCenterData.sections.map { it.code }
        assertEquals(listOf("A", "B", "C", "D", "E", "F", "G"), codes)
        HelpCenterData.sections.forEach { section ->
            assertTrue("Section ${section.code} should have items", section.items.isNotEmpty())
            section.items.forEach { item ->
                assertTrue(item.questionBn.isNotBlank())
                assertTrue(item.answerBn.isNotBlank())
                assertTrue(item.questionEn.isNotBlank())
                assertTrue(item.answerEn.isNotBlank())
            }
        }
    }

    @Test
    fun `help center search matches both Bengali and English keywords`() {
        val fridayMatches = HelpCenterData.sections.flatMap { it.items }.filter { it.matches("friday") }
        val bengaliFridayMatches = HelpCenterData.sections.flatMap { it.items }.filter { it.matches("শুক্রবার") }
        val restrictedMatches = HelpCenterData.sections.flatMap { it.items }.filter { it.matches("Restricted Settings") }
        assertTrue(fridayMatches.isNotEmpty())
        assertTrue(bengaliFridayMatches.isNotEmpty())
        assertTrue(restrictedMatches.isNotEmpty())
    }

    @Test
    fun `open source licenses list is populated`() {
        assertTrue(ThirdPartyLicenses.items.size >= 5)
        assertTrue(ThirdPartyLicenses.items.any { it.library.contains("Noto Sans Bengali") })
    }
}
