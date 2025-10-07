import kotlinx.ast.common.AstSource
import kotlinx.ast.common.ast.Ast
import kotlinx.ast.common.ast.AstNode
import kotlinx.ast.common.ast.AstWithAttachments
import kotlinx.ast.common.ast.DefaultAstNode
import kotlinx.ast.common.ast.DefaultAstTerminal
import kotlinx.ast.common.klass.RawAst
import kotlinx.ast.grammar.kotlin.common.summary
import kotlinx.ast.grammar.kotlin.common.summary.Import
import kotlinx.ast.grammar.kotlin.target.antlr.kotlin.KotlinGrammarAntlrKotlinParser
import kotlinx.cli.ArgParser
import kotlinx.cli.ArgType
import kotlinx.cli.required
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

fun myPrint(
    node: Ast,
    depth: Int,
    list: MutableList<String>,
) {
    // val space = " ".repeat(depth * 2)
    // println(space + node.description)
    if (node.description == "Identifier" && node is DefaultAstTerminal) {
        list.add(node.text)
    }
    if (node is AstNode) {
        node.children.forEach {
            myPrint(it, depth + 1, list)
        }
    }
    if (node is AstWithAttachments) {
        node.attachments.attachments.forEach {
            val attachmentNode = it.value
            if (attachmentNode is RawAst) {
                myPrint(attachmentNode.ast, depth + 1, list)
            }
        }
    }
}

fun doit(input_file: Path) {
    val source = AstSource.File(input_file.toString())
    val kotlinFile = KotlinGrammarAntlrKotlinParser.parseKotlinFile(source)
    kotlinFile.summary(attachRawAst = true)
        .onSuccess { astList ->
            astList.forEach { astNode ->
                if (astNode.description == "importList") {
                    if (astNode is DefaultAstNode) {
                        astNode.children.forEach { importChild ->
                            if (importChild is Import) {
                                var importString = ""
                                importChild.identifier.forEach {
                                    importString += "." + it.identifier
                                }
                                importString = importString.drop(1)
                                println(importString)
                            }
                        }
                    }
                } else {
                    val myList = mutableListOf<String>()
                    myPrint(astNode, 0, myList)
                    println(astNode.description)
                    println(myList)
                }
            }
        }.onFailure { errors ->
            errors.forEach(::println)
        }
}

private fun parseArgs(args: Array<String>): Path {
    val parser = ArgParser("kotlin-ast-parser")
    val input by parser.option(ArgType.String, description = "Input file").required()
    parser.parse(args)
    val result = Paths.get(input)
    if (!Files.exists(result)) {
        println("Input file does not exists")
        println("Relative: " + result.toString())
        println("Absolute: " + result.toAbsolutePath())
    }
    return Paths.get(input)
}

fun main(args: Array<String>) {
    val input = parseArgs(args)
    doit(input)
}
