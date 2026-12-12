package com.alecdorrington.megalingual.grammar

import com.alecdorrington.megalingual.grammar.Gender.{Feminine, Masculine}
import com.alecdorrington.megalingual.grammar.Number.{Plural, Singular}
import com.alecdorrington.megalingual.grammar.romance.Agreement
import munit.FunSuite

class RomanceSuite extends FunSuite:

  test("Spanish nouns take their plurals and determiners"):
    val nota = spanish.Noun.regular("nota", Feminine)
    assertEquals(nota.plural, "notas")
    assertEquals(nota.the, "la nota")
    assertEquals(nota.in(Plural).a, "unas notas")
    assertEquals(
      spanish.Noun.regular("calificación", Feminine).plural,
      "calificaciones",
    )
    assertEquals(
      spanish.Noun.regular("lápiz", Masculine).plural,
      "lápices",
    )
    val comentarios = spanish.Noun.regular("comentario", Masculine).in(Plural)
    assertEquals(
      comentarios.demonstrative,
      "estos comentarios",
    )
    assertEquals(comentarios.your, "sus comentarios")
    assertEquals(
      spanish.Noun.regular("baremo", Masculine).in(Singular).after("de"),
      "del baremo",
    )
    assertEquals(
      spanish
        .Noun(
          "agua",
          "aguas",
          Feminine,
          stressedA = true,
        )
        .the,
      "el agua",
    )

  test("Spanish adjectives agree"):
    assertEquals(
      spanish.Adjective.regular("nuevo"),
      Agreement("nuevo", "nueva", "nuevos", "nuevas"),
    )
    assertEquals(
      spanish.Adjective.regular("útil"),
      Agreement("útil", "útil", "útiles", "útiles"),
    )
    assertEquals(
      spanish.Adjective.regular("trabajador").feminine,
      "trabajadora",
    )

  test("Spanish verbs conjugate, with their spelling changes"):
    val calificar = spanish.Verb.regular("calificar")
    assertEquals(
      calificar.present,
      Persons(
        "califico",
        "calificas",
        "califica",
        "calificamos",
        "calificáis",
        "califican",
      ),
    )
    assertEquals(
      calificar.imperative,
      Imperatives(
        "califica",
        "califique",
        "calificad",
        "califiquen",
      ),
    )
    assertEquals(calificar.gerund, "calificando")
    assertEquals(
      spanish.Verb.regular("comer").imperative.formal,
      "coma",
    )
    assertEquals(
      spanish.Verb.regular("vivir").present.secondPlural,
      "vivís",
    )
    assertEquals(
      spanish.Verb.regular("conocer").present.firstSingular,
      "conozco",
    )
    assertEquals(
      spanish.Verb.regular("escoger").imperative.formal,
      "escoja",
    )
    assertEquals(
      spanish.Verb.regular("pagar").imperative.formal,
      "pague",
    )
    assertEquals(
      spanish.Verb.regular("leer").gerund,
      "leyendo",
    )
    assertEquals(
      spanish.Verb.regular("leer").participle,
      "leído",
    )
    assertEquals(
      spanish.Verb.regular("añadir").followedBy("críticos").present.thirdPlural,
      "añaden críticos",
    )

  test("Portuguese nouns take their plurals and determiners"):
    assertEquals(
      portuguese.Noun.regular("redação", Feminine).plural,
      "redações",
    )
    assertEquals(
      portuguese.Noun.regular("papel", Masculine).plural,
      "papéis",
    )
    assertEquals(
      portuguese.Noun.regular("nuvem", Feminine).plural,
      "nuvens",
    )
    assertEquals(
      portuguese.Noun.regular("mês", Masculine).plural,
      "meses",
    )
    val senha = portuguese.Noun.regular("senha", Feminine)
    assertEquals(senha.the, "a senha")
    assertEquals(senha.a, "uma senha")
    assertEquals(
      senha.in(Singular).after("de"),
      "da senha",
    )
    assertEquals(
      senha.in(Plural).after("a"),
      "às senhas",
    )
    assertEquals(
      portuguese.Noun.regular("link", Masculine).in(Singular).after("por"),
      "pelo link",
    )
    assertEquals(senha.in(Plural).your, "suas senhas")

  test("Portuguese adjectives agree"):
    assertEquals(
      portuguese.Adjective.regular("excluído"),
      Agreement(
        "excluído",
        "excluída",
        "excluídos",
        "excluídas",
      ),
    )
    assertEquals(
      portuguese.Adjective.regular("inglês"),
      Agreement(
        "inglês",
        "inglesa",
        "ingleses",
        "inglesas",
      ),
    )
    assertEquals(
      portuguese.Adjective.regular("verde"),
      Agreement("verde", "verde", "verdes", "verdes"),
    )

  test("Portuguese verbs conjugate, with their spelling changes"):
    val classificar = portuguese.Verb.regular("classificar")
    assertEquals(
      classificar.present.thirdSingular,
      "classifica",
    )
    assertEquals(
      classificar.imperative,
      Imperatives(
        "classifica",
        "classifique",
        "classificai",
        "classifiquem",
      ),
    )
    assertEquals(
      portuguese.Verb.regular("conhecer").present.firstSingular,
      "conheço",
    )
    assertEquals(
      portuguese.Verb.regular("proteger").imperative.formal,
      "proteja",
    )
    assertEquals(
      portuguese.Verb.regular("partir").imperative.familiarPlural,
      "parti",
    )
    assertEquals(
      portuguese.Verb.regular("iniciar").followedBy("sessão").imperative.formal,
      "inicie sessão",
    )

  test("French nouns take their plurals and determiners"):
    val note = french.Noun.regular("note", Feminine)
    assertEquals(note.the, "la note")
    assertEquals(note.in(Plural).the, "les notes")
    assertEquals(note.in(Plural).a, "des notes")
    assertEquals(
      french.Noun.regular("élève", Masculine).the,
      "l'élève",
    )
    assertEquals(
      french.Noun.regular("élève", Masculine).in(Plural).after("à"),
      "aux élèves",
    )
    assertEquals(
      french.Noun.regular("barème", Masculine).in(Singular).after("de"),
      "du barème",
    )
    assertEquals(
      french.Noun.regular("heure", Feminine).in(Singular).after("de"),
      "de l'heure",
    )
    assertEquals(
      french
        .Noun(
          "héros",
          "héros",
          Masculine,
          aspirated = true,
        )
        .the,
      "le héros",
    )
    assertEquals(
      french.Noun.regular("animal", Masculine).plural,
      "animaux",
    )
    assertEquals(
      french.Noun.regular("essai", Masculine).in(Singular).demonstrative,
      "cet essai",
    )
    assertEquals(note.in(Plural).your, "vos notes")

  test("French adjectives agree"):
    assertEquals(
      french.Adjective.regular("noté"),
      Agreement("noté", "notée", "notés", "notées"),
    )
    assertEquals(
      french.Adjective.regular("heureux").feminine,
      "heureuse",
    )
    assertEquals(
      french.Adjective.regular("actif").femininePlural,
      "actives",
    )
    assertEquals(
      french.Adjective.regular("rapide").feminine,
      "rapide",
    )

  test("French verbs conjugate"):
    val noter = french.Verb.regular("noter")
    assertEquals(
      noter.present,
      Persons(
        "note",
        "notes",
        "note",
        "notons",
        "notez",
        "notent",
      ),
    )
    assertEquals(noter.imperative.familiar, "note")
    assertEquals(noter.imperative.formal, "notez")
    assertEquals(
      french.Verb.regular("manger").present.firstPlural,
      "mangeons",
    )
    assertEquals(
      french.Verb.regular("commencer").gerund,
      "commençant",
    )
    assertEquals(
      french.Verb.regular("finir").present.thirdPlural,
      "finissent",
    )
    assertEquals(
      french.Verb.regular("vendre").participle,
      "vendu",
    )

  test("Italian nouns take their plurals and determiners"):
    val voto = italian.Noun.regular("voto", Masculine)
    assertEquals(voto.plural, "voti")
    assertEquals(voto.the, "il voto")
    assertEquals(voto.in(Plural).the, "i voti")
    assertEquals(
      voto.in(Singular).after("di"),
      "del voto",
    )
    val studente = italian.Noun.regular("studente", Masculine)
    assertEquals(studente.the, "lo studente")
    assertEquals(
      studente.in(Plural).the,
      "gli studenti",
    )
    assertEquals(studente.a, "uno studente")
    assertEquals(
      studente.in(Plural).after("a"),
      "agli studenti",
    )
    val esempio = italian.Noun.regular("esempio", Masculine)
    assertEquals(esempio.the, "l'esempio")
    assertEquals(esempio.plural, "esempi")
    val opera = italian.Noun.regular("opera", Feminine)
    assertEquals(opera.the, "l'opera")
    assertEquals(opera.a, "un'opera")
    assertEquals(opera.plural, "opere")
    assertEquals(
      italian.Noun.regular("amica", Feminine).plural,
      "amiche",
    )
    assertEquals(
      italian.Noun.regular("città", Feminine).plural,
      "città",
    )
    assertEquals(
      opera.in(Plural).after("in"),
      "nelle opere",
    )
    assertEquals(voto.in(Plural).a, "dei voti")

  test("Italian adjectives agree"):
    assertEquals(
      italian.Adjective.regular("valutato"),
      Agreement(
        "valutato",
        "valutata",
        "valutati",
        "valutate",
      ),
    )
    assertEquals(
      italian.Adjective.regular("grande"),
      Agreement("grande", "grande", "grandi", "grandi"),
    )

  test("Italian verbs conjugate, with their spelling changes"):
    val valutare = italian.Verb.regular("valutare")
    assertEquals(
      valutare.present,
      Persons(
        "valuto",
        "valuti",
        "valuta",
        "valutiamo",
        "valutate",
        "valutano",
      ),
    )
    assertEquals(
      valutare.imperative,
      Imperatives(
        "valuta",
        "valuti",
        "valutate",
        "valutino",
      ),
    )
    assertEquals(
      italian.Verb.regular("cercare").present.secondSingular,
      "cerchi",
    )
    assertEquals(
      italian.Verb.regular("cercare").present.firstPlural,
      "cerchiamo",
    )
    assertEquals(
      italian.Verb.regular("mangiare").present.firstPlural,
      "mangiamo",
    )
    assertEquals(
      italian.Verb.regular("vincere").present.secondSingular,
      "vinci",
    )
    assertEquals(
      italian.Verb.regular("credere").imperative.formal,
      "creda",
    )
    assertEquals(
      italian.Verb.regular("dormire").participle,
      "dormito",
    )
    assertEquals(
      italian.Verb.incoative("finire").present,
      Persons(
        "finisco",
        "finisci",
        "finisce",
        "finiamo",
        "finite",
        "finiscono",
      ),
    )
    assertEquals(
      italian.Verb.incoative("finire").imperative.formal,
      "finisca",
    )

  test("Catalan nouns take their plurals and determiners"):
    val nota = catalan.Noun.regular("nota", Feminine)
    assertEquals(nota.plural, "notes")
    assertEquals(nota.the, "la nota")
    assertEquals(
      catalan.Noun.regular("llengua", Feminine).plural,
      "llengües",
    )
    assertEquals(
      catalan.Noun.regular("boca", Feminine).plural,
      "boques",
    )
    assertEquals(
      catalan.Noun.regular("avaluació", Feminine).plural,
      "avaluacions",
    )
    assertEquals(
      catalan.Noun.regular("alumne", Masculine).the,
      "l'alumne",
    )
    assertEquals(
      catalan.Noun.regular("hora", Feminine).the,
      "l'hora",
    )
    assertEquals(
      catalan.Noun.regular("universitat", Feminine).the,
      "la universitat",
    )
    assertEquals(
      catalan.Noun.regular("alumne", Masculine).in(Plural).after("de"),
      "dels alumnes",
    )
    assertEquals(
      catalan.Noun.regular("text", Masculine).in(Singular).after("per"),
      "pel text",
    )

  test("Catalan adjectives agree"):
    assertEquals(
      catalan.Adjective.regular("avaluat"),
      Agreement(
        "avaluat",
        "avaluada",
        "avaluats",
        "avaluades",
      ),
    )
    assertEquals(
      catalan.Adjective.regular("famós"),
      Agreement("famós", "famosa", "famosos", "famoses"),
    )
    assertEquals(
      catalan.Adjective.regular("amable").feminine,
      "amable",
    )
    assertEquals(
      catalan.Adjective.regular("fosc").femininePlural,
      "fosques",
    )

  test("Catalan verbs conjugate, with their spelling changes"):
    val avaluar = catalan.Verb.regular("avaluar")
    assertEquals(
      avaluar.present,
      Persons(
        "avaluo",
        "avalues",
        "avalua",
        "avaluem",
        "avalueu",
        "avaluen",
      ),
    )
    assertEquals(
      avaluar.imperative,
      Imperatives("avalua", "avaluï", "avalueu", "avaluïn"),
    )
    assertEquals(
      catalan.Verb.regular("buscar").present.secondSingular,
      "busques",
    )
    assertEquals(
      catalan.Verb.regular("començar").present.firstPlural,
      "comencem",
    )
    assertEquals(
      catalan.Verb.regular("servir").present.firstSingular,
      "serveixo",
    )
    assertEquals(
      catalan.Verb.pure("dormir").present.thirdSingular,
      "dorm",
    )
    assertEquals(
      catalan.Verb.regular("perdre").participle,
      "perdut",
    )

  test(
    "Spanish and Portuguese -car and -gar verbs keep their sound in commands",
  ):
    assertEquals(
      spanish.Verb.regular("agregar").imperative.formal,
      "agregue",
    )
    assertEquals(
      spanish.Verb.regular("verificar").imperative.formal,
      "verifique",
    )
    assertEquals(
      portuguese.Verb.regular("buscar").imperative.formal,
      "busque",
    )
    assertEquals(
      portuguese.Verb.regular("pagar").imperative.formal,
      "pague",
    )
    assertEquals(
      portuguese.Verb.regular("classificar").imperative.formalPlural,
      "classifiquem",
    )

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
