package com.alecdorrington.megalingual.grammar

import com.alecdorrington.megalingual.grammar.english.{Article, Noun, Verb}
import munit.FunSuite

class EnglishSuite extends FunSuite:

  test("Regular nouns take their plurals"):
    assertEquals(Noun.regular("mark").plural, "marks")
    assertEquals(Noun.regular("box").plural, "boxes")
    assertEquals(
      Noun.regular("entry").plural,
      "entries",
    )
    assertEquals(Noun.regular("day").plural, "days")

  test("A noun takes a or an by its sound"):
    assertEquals(Noun.regular("mark").a, "a mark")
    assertEquals(Noun.regular("essay").a, "an essay")
    assertEquals(Article.indefinite("hour"), "an")
    assertEquals(Article.indefinite("user"), "a")

  test("Regular verbs take their forms"):
    assertEquals(
      Verb.regular("grade"),
      Verb(
        "grade",
        "grades",
        "graded",
        "graded",
        "grading",
        Noun("grader", "graders"),
      ),
    )
    assertEquals(
      Verb.regular("mark"),
      Verb(
        "mark",
        "marks",
        "marked",
        "marked",
        "marking",
        Noun("marker", "markers"),
      ),
    )
    assertEquals(Verb.regular("try").past, "tried")
    assertEquals(Verb.regular("try").gerund, "trying")
    assertEquals(Verb.regular("see").gerund, "seeing")
    assertEquals(Verb.regular("die").gerund, "dying")
    assertEquals(
      Verb.regular("finish").third,
      "finishes",
    )
    assertEquals(Verb.doubling("stop").past, "stopped")
    assertEquals(
      Verb.doubling("stop").gerund,
      "stopping",
    )

  test("A verb followed by a particle keeps it in every form"):
    val signIn = Verb.regular("sign").followedBy("in")
    assertEquals(signIn.third, "signs in")
    assertEquals(signIn.past, "signed in")
