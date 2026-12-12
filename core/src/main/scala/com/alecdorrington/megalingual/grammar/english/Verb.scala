package com.alecdorrington.megalingual.grammar.english

import com.alecdorrington.megalingual.grammar.Spelling

/**
  * An English verb.
  *
  * @param base
  *   The base form, as `mark`, which is also its infinitive and imperative.
  * @param third
  *   The third person singular of the present tense, as `marks`.
  * @param past
  *   The past tense, as `marked`.
  * @param participle
  *   The past participle, as `marked`.
  * @param gerund
  *   The present participle and gerund, as `marking`.
  * @param agent
  *   The noun for whoever does it, as `marker`.
  */
final case class Verb
  (
    base: String,
    third: String,
    past: String,
    participle: String,
    gerund: String,
    agent: Noun,
  ):

  /**
    * The verb followed by a particle or object in every form, as `sign in` or
    * `give feedback`. Its agent is kept as it was.
    *
    * @param words
    *   What follows the verb.
    * @return
    *   This verb, each form followed by the words.
    */
  def followedBy(words: String): Verb = copy(
    base = s"$base $words",
    third = s"$third $words",
    past = s"$past $words",
    participle = s"$participle $words",
    gerund = s"$gerund $words",
  )

object Verb:

  /**
    * A verb all of whose forms English writes by its usual rules: `marks`,
    * `marked`, `marking`, `marker`; `grades`, `graded`, `grading`, `grader`;
    * `tries`, `tried`, `trying`, `trier`.
    *
    * @param base
    *   The base form.
    * @return
    *   The verb.
    */
  def regular(base: String): Verb = written(base, base)

  /**
    * A regular verb doubling its last consonant before an ending, as `stop`
    * does (`stopped`, `stopping`, `stopper`). Which verbs do depends on their
    * stress, so it is never guessed.
    *
    * @param base
    *   The base form.
    * @return
    *   The verb.
    */
  def doubling(base: String): Verb = written(base, Spelling.doubled(base))

  /** A regular verb whose endings follow `stem`. */
  private def written(base: String, stem: String): Verb = Verb(
    base,
    Rules.plural(base),
    Rules.withE(stem, "ed"),
    Rules.withE(stem, "ed"),
    Rules.gerund(stem),
    Noun.regular(Rules.withE(stem, "er")),
  )
