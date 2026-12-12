package com.alecdorrington.megalingual.grammar

import com.alecdorrington.megalingual.{Language, Plural}
import munit.FunSuite

class SharedSuite extends FunSuite:

  test("A countable word takes the form of each count's category"):
    val task = Countable("task", "tasks")
    assertEquals(
      task.counting(1, Language.BritishEnglish),
      "1 task",
    )
    assertEquals(
      task.counting(0, Language.BritishEnglish),
      "0 tasks",
    )
    val zadanie = Countable(
      "zadań",
      Map(
        Plural.One -> "zadanie",
        Plural.Few -> "zadania",
      ),
    )
    assertEquals(
      zadanie.of(1, Language.Polish),
      "zadanie",
    )
    assertEquals(
      zadanie.of(3, Language.Polish),
      "zadania",
    )
    assertEquals(zadanie.of(5, Language.Polish), "zadań")

  test("A word agrees with a gender and a number"):
    val forms = Agreement("nuevo", "nueva", "nuevos", "nuevas")
    assertEquals(
      forms(Gender.Feminine, Number.Plural),
      "nuevas",
    )
    assertEquals(
      forms(Gender.Masculine, Number.Singular),
      "nuevo",
    )
