import IdeSettings.packagePrefix
import sbt._
import sbt.Keys._
import sbtunidoc.BaseUnidocPlugin.autoImport.*
import sbtunidoc.ScalaUnidocPlugin

val scala3 = "3.10.1"

ThisBuild / scalaVersion := scala3

ThisBuild / scalacOptions ++= Seq(
  "-explain",
  "-explain-types",
  "-explain-cyclic",
  "-deprecation",
  "-feature",
  "-unchecked",
  "-Wunused:all",
)

// Every project is named after the library so as not to clash with the
// projects of a build that includes this one by reference. Each module's
// sources are pinned to this build's base, which a matrix would otherwise
// resolve against the working directory, not this build's when another build
// includes it. The core, built for both the JVM and JS, keeps its sources in
// their packages' directories rather than under a package prefix, as IntelliJ
// never gives one to the sources the two share.

/** Languages, their names, flags and plural rules, with no Laminar. */
lazy val megalingual = projectMatrix
  .in(file("core"))
  .settings(
    name            := "megalingual",
    sourceDirectory := (ThisBuild / baseDirectory).value / "core" / "src",
    Dependencies.circe,
    Dependencies.munit,
  )
  .jvmPlatform(
    scalaVersions = Seq(scala3),
    // An sbt 2.0.x classloader bug hides Test-scoped dependencies from
    // in-process test runs (NoClassDefFoundError: munit/FunSuite).
    settings = Seq(Test / fork := true),
  )
  .jsPlatform(scalaVersions = Seq(scala3))

/** The Laminar picker, and what else touches a browser's page. */
lazy val `megalingual-laminar` = projectMatrix
  .in(file("laminar"))
  .dependsOn(megalingual, `megalingual-web`)
  .settings(
    name            := "megalingual-laminar",
    packagePrefix   := "com.alecdorrington.megalingual.laminar",
    sourceDirectory := (ThisBuild / baseDirectory).value / "laminar" / "src",
    Dependencies.laminar,
    Dependencies.munit,
  )
  .jsPlatform(scalaVersions = Seq(scala3))

/**
  * What the browser knows of its user's languages, how it writes numbers and
  * dates in a language, and its voices, which say text aloud, with no Laminar.
  */
lazy val `megalingual-web` = projectMatrix
  .in(file("web"))
  .dependsOn(megalingual)
  .settings(
    name            := "megalingual-web",
    packagePrefix   := "com.alecdorrington.megalingual.web",
    sourceDirectory := (ThisBuild / baseDirectory).value / "web" / "src",
    Dependencies.catsEffect,
    Dependencies.scalajsDom,
    Dependencies.munit,
    Dependencies.munitCatsEffect,
  )
  .jsPlatform(scalaVersions = Seq(scala3))

lazy val `megalingual-root` = project
  .in(file("."))
  .enablePlugins(ScalaUnidocPlugin)
  .aggregate(
    megalingual.projectRefs ++ `megalingual-laminar`.projectRefs ++
      `megalingual-web`.projectRefs *,
  )
  .settings(
    publish / skip := true,

    // Every module documented from JavaScript, where every one is built, so
    // that the core's pages link to the others'.
    ScalaUnidoc / unidoc / unidocProjectFilter := inProjects(
      megalingual.js(scala3),
      `megalingual-laminar`.js(scala3),
      `megalingual-web`.js(scala3),
    ),
    // sbt already names the project to Scaladoc, after its artifact, so that
    // name is replaced: an option given twice is warned of.
    ScalaUnidoc / unidoc / scalacOptions ~= { options =>
      val (before, after) = options.span(_ != "-project")
      before ++ Seq("-project", "Megalingual") ++ after.drop(2)
    },
  )
