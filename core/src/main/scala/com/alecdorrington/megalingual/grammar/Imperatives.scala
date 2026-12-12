package com.alecdorrington.megalingual.grammar

/**
  * A verb's command to each way of addressing someone: familiarly or formally,
  * one person or several (`tú`, `usted`, `vosotros`, `ustedes`; `du`, `Sie`,
  * `ihr`, `Sie`). A language addressing fewer ways gives one form to several.
  *
  * @param familiar
  *   The command to one person addressed familiarly.
  * @param formal
  *   The command to one person addressed formally.
  * @param familiarPlural
  *   The command to several addressed familiarly.
  * @param formalPlural
  *   The command to several addressed formally.
  */
final case class Imperatives
  (
    familiar: String,
    formal: String,
    familiarPlural: String,
    formalPlural: String,
  ):

  /**
    * The commands changed alike.
    *
    * @param change
    *   What to do to each command.
    * @return
    *   These commands, each changed.
    */
  def map(change: String => String): Imperatives = Imperatives(
    change(familiar),
    change(formal),
    change(familiarPlural),
    change(formalPlural),
  )

object Imperatives:

  /**
    * The same command however one is addressed, as English has.
    *
    * @param form
    *   The command.
    * @return
    *   The commands.
    */
  def alike(form: String): Imperatives = Imperatives(form, form, form, form)
