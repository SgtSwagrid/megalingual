package com.alecdorrington.megalingual.grammar

/**
  * A verb conjugated by person, with a command to each way of addressing
  * someone, as the Romance and Germanic languages conjugate.
  *
  * @tparam V
  *   The verb's own type.
  */
trait Conjugated[V <: Conjugated[V]]:

  /**
    * The infinitive.
    *
    * @return
    *   The infinitive.
    */
  def infinitive: String

  /**
    * The present tense.
    *
    * @return
    *   Its form for each person.
    */
  def present: Persons

  /**
    * The commands.
    *
    * @return
    *   Its command to each way of addressing someone.
    */
  def imperative: Imperatives

  /**
    * The past participle.
    *
    * @return
    *   The participle.
    */
  def participle: String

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
    * The verb followed by words in every form, as `poner nota` or `iniciar
    * sessão`.
    *
    * @param words
    *   What follows the verb.
    * @return
    *   This verb, each form followed by the words.
    */
  final def followedBy(words: String): V = map(form => s"$form $words")
