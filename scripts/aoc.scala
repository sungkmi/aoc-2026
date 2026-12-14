//> using scala "3.3.7"
//> using nativeVersion "0.5.12"

import java.io.File
import java.nio.file.{Files, Path}
import java.util.concurrent.TimeUnit
import scala.util.control.NonFatal

object Aoc:
  private lazy val root = Path.of(scala.scalanative.runtime.filename).toRealPath().getParent
  private val primary = List("lean", "j")
  private val languages = primary ++ List("scala", "rust")
  private val usage = """Usage:
    |  aoc run LANGUAGE DAY [INPUT]
    |  aoc test LANGUAGE DAY
    |  aoc compare DAY [INPUT] [--languages LANGUAGE ...]
    |  aoc smoke [--languages lean j]
    |Languages: lean, j, scala, rust. Default comparison: lean j.""".stripMargin

  private def fail(message: String): Nothing = throw new IllegalArgumentException(message)

  private def dayId(raw: String): String =
    val n = raw.toIntOption.filter(d => d >= 1 && d <= 25).getOrElse(fail("day must be in 1..25"))
    f"$n%02d"

  private def selected(args: List[String], allowed: List[String]): List[String] =
    args match
      case Nil => primary
      case "--languages" :: names if names.nonEmpty && names.forall(allowed.contains) => names.distinct
      case _ => fail(s"expected --languages followed by one or more of ${allowed.mkString(", ")}")

  private case class Answers(first: String, second: String):
    def printLines(): Unit =
      println(first)
      println(second)

  private def answers(text: String, source: String): Answers =
    text.linesIterator.toList match
      case List(a, b) if a.trim.nonEmpty && b.trim.nonEmpty => Answers(a, b)
      case _ => fail(s"$source: expected exactly two nonempty answer lines")

  private def run(lang: String, day: Option[String], input: Path): Answers =
    val path = input.toRealPath().toString
    val (cwd, source, command) = (lang, day) match
      case ("lean", _) =>
        val file = day.fold("Smoke.lean")(d => s"Days/Day$d.lean")
        (root.resolve("lean"), file, List("lake", "env", "lean", "--run", file, path))
      case ("j", _) =>
        val file = day.fold("smoke.ijs")(d => s"days/day$d.ijs")
        (root.resolve("j"), file, List(sys.env.getOrElse("JCONSOLE", "jconsole"), file, path))
      case ("scala", Some(d)) =>
        val file = s"scala/Day$d.scala"
        (root, file, List(sys.env.getOrElse("SCALA", "scala"), "run", file, "--", path))
      case ("rust", Some(d)) =>
        val cmd = List(sys.env.getOrElse("CARGO", "cargo"), "run", "--quiet", "--bin", s"day$d", "--", path)
        (root.resolve("rust"), s"src/bin/day$d.rs", cmd)
      case _ => fail(s"unsupported language: $lang")

    if !Files.isRegularFile(cwd.resolve(source)) then fail(s"missing source: ${cwd.resolve(source)}")
    // Redirect stdout so a full pipe cannot block the child while we wait.
    val output = Files.createTempFile("aoc-", ".out")
    try
      val child = new ProcessBuilder(command*)
        .directory(cwd.toFile)
        .redirectInput(new File("/dev/null"))
        .redirectError(ProcessBuilder.Redirect.INHERIT)
        .redirectOutput(output.toFile)
        .start()
      if !child.waitFor(120, TimeUnit.SECONDS) then
        child.destroyForcibly().waitFor()
        fail(s"$lang timed out after 120 seconds")
      val text = Files.readString(output)
      if child.exitValue() != 0 then fail(s"$lang exited ${child.exitValue()}: $text")
      answers(text, lang)
    finally Files.deleteIfExists(output)

  private def check(lang: String, day: Option[String], input: Path): Unit =
    val expectedPath = input.resolveSibling(input.getFileName.toString.stripSuffix(".in") + ".out")
    val expected = answers(Files.readString(expectedPath), expectedPath.toString)
    val actual = run(lang, day, input)
    if actual != expected then fail(s"$lang: $input: expected $expected, got $actual")
    println(s"PASS $lang: ${input.getFileName}")

  private def fixtures(day: String): List[Path] =
    List("tests", "tests/local").flatMap { base =>
      val dir = root.resolve(base).resolve(s"day$day").toFile
      if !dir.isDirectory then Nil
      else dir.listFiles().toList.filter(_.getName.endsWith(".in")).sortBy(_.getName).map(_.toPath)
    }

  private def input(day: String, args: List[String]): Path = args match
    case Nil => root.resolve(s"inputs/day$day.txt")
    case List(file) => Path.of(file)
    case _ => fail(usage)

  private def execute(args: List[String]): Unit = args match
    case "smoke" :: flags =>
      selected(flags, primary).foreach(lang => check(lang, None, root.resolve("tests/smoke.in")))
    case "run" :: lang :: raw :: rest if languages.contains(lang) =>
      val day = dayId(raw)
      run(lang, Some(day), input(day, rest)).printLines()
    case List("test", lang, raw) if languages.contains(lang) =>
      val day = dayId(raw)
      val cases = fixtures(day)
      if cases.isEmpty then fail("no fixtures; add original .in/.out pairs")
      cases.foreach(path => check(lang, Some(day), path))
    case "compare" :: raw :: rest =>
      val day = dayId(raw)
      val (paths, flags) = rest.span(_ != "--languages")
      val langs = selected(flags, languages)
      if langs.size < 2 then fail("compare needs at least two distinct languages")
      val path = input(day, paths)
      val results = langs.map(lang => lang -> run(lang, Some(day), path))
      if results.map(_._2).distinct.size != 1 then fail(s"implementations disagree: ${results.mkString(", ")}")
      println(s"AGREE: ${langs.mkString(", ")}")
      results.head._2.printLines()
    case _ => fail(usage)

  def main(args: Array[String]): Unit =
    try
      if args.exists(a => a == "--help" || a == "-h") then println(usage)
      else execute(args.toList)
    catch
      case NonFatal(error) =>
        System.err.println(s"ERROR: ${error.getMessage}")
        sys.exit(1)
