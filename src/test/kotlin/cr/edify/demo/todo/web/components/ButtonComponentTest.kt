package cr.edify.demo.todo.web.components

import io.kotest.core.Tuple3
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import it.skrape.core.htmlDocument
import it.skrape.matchers.toBePresentTimes
import it.skrape.selects.html5.button
import kotlinx.html.ButtonType

class ButtonComponentTest : FunSpec({
    context("should render the default HTML button type") {
        withData(
            mapOf(
                "should render a red default type button" to Pair("red submit button", ButtonRed),
                "should render a blue default type button" to Pair("blue submit button", ButtonBlue),
            )
        ) { btnProps ->
            val html = buildFragment { btn(btnProps.first, btnProps.second) }

            htmlDocument(html) {
                button {
                    withClass = "btn"
                    findAll {
                        toBePresentTimes(1)
                        forEach { button ->
                            button.className shouldContain "btn"
                            button.className shouldContain btnProps.second.cssClass
                            button.text shouldBe btnProps.first
                            button.attribute("type") shouldBe ButtonType.submit.realValue
                        }
                    }
                }
            }
        }
    }

    context("should render a HTML button") {
        withData(
            mapOf(
                "should render a red submit button" to Tuple3("red submit button", ButtonRed, ButtonType.submit),
                "should render a blue submit button" to Tuple3("blue submit button", ButtonBlue, ButtonType.submit),

                "should render a red reset button" to Tuple3("red reset button", ButtonRed, ButtonType.reset),
                "should render a blue reset button" to Tuple3("blue reset button", ButtonBlue, ButtonType.reset),

                "should render a red button" to Tuple3("red button", ButtonRed, ButtonType.button),
                "should render a blue button" to Tuple3("blue button", ButtonBlue, ButtonType.button),
            )
        ) { btnProps ->
            val html = buildFragment { btn(btnProps.a, btnProps.b, btnProps.c) }

            htmlDocument(html) {
                button {
                    withClass = "btn"
                    findAll {
                        toBePresentTimes(1)
                        forEach { button ->
                            button.className shouldContain "btn"
                            button.className shouldContain btnProps.b.cssClass
                            button.text shouldBe btnProps.a
                            button.attribute("type") shouldBe btnProps.c.realValue
                        }
                    }
                }
            }
        }
    }
})
