package com.findsmth.domain.skill

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ObjectSkillCatalogTest {

    @Test
    fun mugGetsPhysicalSkillsNotFluff() {
        val skills = ObjectSkillCatalog.skillsFor("Кружка", "Посуда", "ru")
        assertEquals("Прочность", skills[0].name)
        assertEquals("Объём", skills[1].name)
    }

    @Test
    fun rejectsFluffSkillsFromAi() {
        val normalized = ObjectSkillCatalog.normalize(
            existing = listOf(
                com.findsmth.domain.model.CardSkill("Милота", 70),
                com.findsmth.domain.model.CardSkill("Уют", 44)
            ),
            name = "Кружка",
            type = "Посуда",
            locale = "ru"
        )
        assertFalse(normalized.any { ObjectSkillCatalog.isFluffSkill(it.name) })
        assertEquals("Прочность", normalized[0].name)
    }

    @Test
    fun isFluffSkillDetectsCuteness() {
        assertTrue(ObjectSkillCatalog.isFluffSkill("Милота"))
        assertTrue(ObjectSkillCatalog.isFluffSkill("Cuteness"))
        assertFalse(ObjectSkillCatalog.isFluffSkill("Прочность"))
    }
}
