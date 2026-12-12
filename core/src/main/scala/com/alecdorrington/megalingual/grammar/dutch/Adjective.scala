package com.alecdorrington.megalingual.grammar.dutch

/**
  * A Dutch adjective.
  *
  * @param base
  *   The uninflected form, as `groot`.
  * @param inflected
  *   The form with `e`, as `grote`.
  */
final case class Adjective(base: String, inflected: String)

object Adjective:

  /**
    * An adjective whose inflected form adds `e` as written, as `nieuw` and
    * `nieuwe`. One whose spelling changes (`grote`, `dikke`) is written out
    * whole.
    *
    * @param base
    *   The uninflected form.
    * @return
    *   The adjective.
    */
  def regular(base: String): Adjective = Adjective(
    base,
    if base.endsWith("e") then base else base + "e",
  )
