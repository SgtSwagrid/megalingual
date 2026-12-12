package com.alecdorrington.megalingual.grammar.nordic

/**
  * A verb with one form for every person in each tense, as the Scandinavian
  * languages conjugate.
  *
  * @tparam V
  *   The verb's own type.
  */
trait Tensed[V <: Tensed[V]]:

  /**
    * The infinitive.
    *
    * @return
    *   The infinitive, without its marker (`att`, `at`).
    */
  def infinitive: String

  /**
    * The present tense.
    *
    * @return
    *   The present tense.
    */
  def present: String

  /**
    * The past tense.
    *
    * @return
    *   The past tense.
    */
  def past: String

  /**
    * The supine, which the perfect tenses take.
    *
    * @return
    *   The supine.
    */
  def supine: String

  /**
    * The command.
    *
    * @return
    *   The command.
    */
  def imperative: String

  /**
    * The verb with every form changed alike.
    *
    * @param change
    *   What to do to each form.
    * @return
    *   This verb, each form changed.
    */
  def map(change: String => String): V

  /**
    * The verb followed by words in every form, as `logga in`.
    *
    * @param words
    *   What follows the verb.
    * @return
    *   This verb, each form followed by the words.
    */
  final def followedBy(words: String): V = map(form => s"$form $words")
