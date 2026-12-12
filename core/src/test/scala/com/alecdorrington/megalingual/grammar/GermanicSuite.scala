package com.alecdorrington.megalingual.grammar

import com.alecdorrington.megalingual.grammar.Case.{
  Accusative, Dative, Genitive, Nominative,
}
import com.alecdorrington.megalingual.grammar.Gender.{
  Common, Feminine, Masculine, Neuter,
}
import com.alecdorrington.megalingual.grammar.Number.{Plural, Singular}
import munit.FunSuite

class GermanicSuite extends FunSuite:

  private val lehrer = german.Noun("Lehrer", "Lehrer", Masculine)
  private val note   = german.Noun("Note", "Noten", Feminine)
  private val text   = german.Noun("Text", "Texte", Masculine)
  private val neu    = german.Adjective("neu")

  test("German nouns decline"):
    assertEquals(lehrer(Genitive, Singular), "Lehrers")
    assertEquals(lehrer(Dative, Plural), "Lehrern")
    assertEquals(text(Genitive, Singular), "Textes")
    assertEquals(note(Dative, Plural), "Noten")
    val student = german.Noun(
      "Student",
      "Studenten",
      Masculine,
      weak = true,
    )
    assertEquals(
      student(Accusative, Singular),
      "Studenten",
    )
    assertEquals(
      student(Nominative, Singular),
      "Student",
    )

  test("German determiners and adjectives decline"):
    assertEquals(
      lehrer.the(Dative, Singular, neu),
      "dem neuen Lehrer",
    )
    assertEquals(
      lehrer.a(Nominative, neu),
      "ein neuer Lehrer",
    )
    assertEquals(
      lehrer.a(Accusative, neu),
      "einen neuen Lehrer",
    )
    assertEquals(
      note.your(Nominative, Plural),
      "Ihre Noten",
    )
    assertEquals(
      note.no(Accusative, Singular),
      "keine Note",
    )
    assertEquals(
      note.demonstrative(Dative, Plural),
      "diesen Noten",
    )
    assertEquals(
      note.bare(Nominative, Plural, neu),
      "neue Noten",
    )
    assertEquals(
      text.the(Genitive, Singular),
      "des Textes",
    )
    assertEquals(
      german.Noun("Heft", "Hefte", Neuter).a(Nominative, neu),
      "ein neues Heft",
    )
    assertEquals(
      german.Adjective("dunkel").stem,
      "dunkl",
    )

  test("German verbs conjugate"):
    val bewerten = german.Verb.regular("bewerten")
    assertEquals(
      bewerten.present,
      Persons(
        "bewerte",
        "bewertest",
        "bewertet",
        "bewerten",
        "bewertet",
        "bewerten",
      ),
    )
    assertEquals(bewerten.participle, "bewertet")
    assertEquals(
      bewerten.imperative,
      Imperatives(
        "bewerte",
        "bewerten Sie",
        "bewertet",
        "bewerten Sie",
      ),
    )
    val machen = german.Verb.regular("machen")
    assertEquals(machen.participle, "gemacht")
    assertEquals(machen.imperative.familiar, "mach")
    assertEquals(
      german.Verb.regular("sammeln").present.firstSingular,
      "sammle",
    )
    assertEquals(
      german.Verb.regular("heißen").present.secondSingular,
      "heißt",
    )
    assertEquals(
      german.Verb.regular("öffnen").present.secondSingular,
      "öffnest",
    )
    assertEquals(
      german.Verb.regular("studieren").participle,
      "studiert",
    )
    val anmelden = german.Verb.regular("melden").separable("an")
    assertEquals(anmelden.infinitive, "anmelden")
    assertEquals(
      anmelden.present.thirdSingular,
      "meldet an",
    )
    assertEquals(anmelden.participle, "angemeldet")
    assertEquals(
      anmelden.imperative.formal,
      "melden Sie an",
    )

  test("Dutch nouns, adjectives and verbs"):
    val cijfer = dutch.Noun.regular("cijfer", Neuter)
    assertEquals(cijfer.plural, "cijfers")
    assertEquals(cijfer.the(Singular), "het cijfer")
    assertEquals(cijfer.the(Plural), "de cijfers")
    val nieuw = dutch.Adjective.regular("nieuw")
    assertEquals(cijfer.a(nieuw), "een nieuw cijfer")
    assertEquals(
      cijfer.the(Singular, nieuw),
      "het nieuwe cijfer",
    )
    assertEquals(
      cijfer.demonstrative(Singular),
      "dit cijfer",
    )
    assertEquals(
      dutch.Noun.regular("tekst", Common).a(nieuw),
      "een nieuwe tekst",
    )
    assertEquals(
      dutch.Noun.regular("auto", Common).plural,
      "auto's",
    )
    assertEquals(
      dutch.Verb.regular("werken", "werk").participle,
      "gewerkt",
    )
    assertEquals(
      dutch.Verb.regular("bellen", "bel").participle,
      "gebeld",
    )
    assertEquals(
      dutch.Verb.regular("leven", "leef").participle,
      "geleefd",
    )
    assertEquals(
      dutch.Verb.regular("beoordelen", "beoordeel").participle,
      "beoordeeld",
    )
    assertEquals(
      dutch.Verb.regular("werken", "werk").present.secondSingular,
      "werkt",
    )

  test("Swedish nouns, adjectives and verbs"):
    assertEquals(
      swedish.Noun.regular("bil", Common),
      swedish.Noun(
        "bil",
        "bilen",
        "bilar",
        "bilarna",
        Common,
      ),
    )
    assertEquals(
      swedish.Noun.regular("flicka", Common).definitePlural,
      "flickorna",
    )
    assertEquals(
      swedish.Noun.regular("hus", Neuter).the(Singular),
      "huset",
    )
    assertEquals(
      swedish.Noun.regular("äpple", Neuter).plural,
      "äpplen",
    )
    assertEquals(
      swedish.Noun.regular("hus", Neuter).a,
      "ett hus",
    )
    assertEquals(
      swedish.Adjective.regular("stor")(Neuter, Singular),
      "stort",
    )
    assertEquals(
      swedish.Verb.regular("tala"),
      swedish.Verb(
        "tala",
        "talar",
        "talade",
        "talat",
        "tala",
      ),
    )
    assertEquals(
      swedish.Verb.second("läsa").past,
      "läste",
    )
    assertEquals(
      swedish.Verb.second("bedöma").past,
      "bedömde",
    )
    assertEquals(
      swedish.Verb.second("köra").present,
      "kör",
    )
    assertEquals(
      swedish.Verb.regular("logga").followedBy("in").present,
      "loggar in",
    )

  test("Danish nouns, adjectives and verbs"):
    assertEquals(
      danish.Noun.regular("elev", Common),
      danish.Noun(
        "elev",
        "eleven",
        "elever",
        "eleverne",
        Common,
      ),
    )
    assertEquals(
      danish.Noun.regular("pige", Common).definitePlural,
      "pigerne",
    )
    assertEquals(
      danish.Noun.regular("år", Neuter).the(Singular),
      "året",
    )
    assertEquals(
      danish.Noun.regular("år", Neuter).a,
      "et år",
    )
    assertEquals(
      danish.Adjective.regular("stor")(Common, Plural),
      "store",
    )
    assertEquals(
      danish.Verb.regular("lave"),
      danish.Verb("lave", "laver", "lavede", "lavet", "lav"),
    )
    assertEquals(
      danish.Verb.second("spise").past,
      "spiste",
    )
    assertEquals(
      danish.Verb.second("bedømme").imperative,
      "bedøm",
    )

  test("Norwegian nouns, adjectives and verbs"):
    assertEquals(
      norwegian.Noun.regular("elev", Masculine),
      norwegian.Noun(
        "elev",
        "eleven",
        "elever",
        "elevene",
        Masculine,
      ),
    )
    assertEquals(
      norwegian.Noun.regular("jente", Feminine).definite,
      "jenta",
    )
    assertEquals(
      norwegian.Noun.regular("jente", Feminine).a,
      "ei jente",
    )
    assertEquals(
      norwegian.Noun.regular("eple", Neuter).the(Plural),
      "eplene",
    )
    assertEquals(
      norwegian.Adjective.regular("stor")(Neuter, Singular),
      "stort",
    )
    assertEquals(
      norwegian.Verb.regular("snakke"),
      norwegian.Verb(
        "snakke",
        "snakker",
        "snakket",
        "snakket",
        "snakk",
      ),
    )
    assertEquals(
      norwegian.Verb.second("vurdere").supine,
      "vurdert",
    )
