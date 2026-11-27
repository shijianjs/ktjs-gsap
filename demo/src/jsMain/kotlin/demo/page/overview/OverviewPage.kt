package demo.page.overview

import demo.API_URL
import demo.DOCS_URL
import demo.SOURCE_URL
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.page.ink
import io.github.shijianjs.ktjs.demo.page.opensInNewTab
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.element.unaryPlus
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.invoke
import web.html.HtmlTagName

/**
 * Landing page: what the library wraps, how it is consumed, where the reference lives.
 *
 * The sections are plain blocks, not components: they have nothing to swap at run time, so a component
 * per section would only add indirection.
 */
internal class OverviewPage : DemoPage() {

    init {
        addLink(overviewTexts.bind(HtmlTagName.a { textContent = ""; href = DOCS_URL; opensInNewTab() }) { textContent = it.docsLink })
        addLink(overviewTexts.bind(HtmlTagName.a { textContent = ""; href = API_URL; opensInNewTab() }) { textContent = it.apiLink })
        addLink(overviewTexts.bind(HtmlTagName.a { textContent = ""; href = SOURCE_URL; opensInNewTab() }) { textContent = it.sourceLink })

        val purpose = SectionBlock.NAME { show() }
        overviewTexts.bind(purpose.heading) { textContent = it.purposeHeading }

        // One `li` per bullet, each bound to its own string: a language switch rewrites the text and
        // leaves the list itself alone.
        val bullets = HtmlTagName.ul {
            List(4) { index -> overviewTexts.bind(+HtmlTagName.li()) { textContent = it.bullets.getOrNull(index).orEmpty() } }
        }
        purpose.body.append(overviewTexts.bind(HtmlTagName.p()) { textContent = it.body }, bullets)

        val coordinates = SectionBlock.NAME { show() }
        overviewTexts.bind(coordinates.heading) { textContent = it.coordinatesHeading }
        overviewTexts.bind(coordinates.hint) { textContent = it.coordinatesNote }
        coordinates.body.append(
            Row.NAME { add(HtmlTagName.code { ink(); textContent = "implementation(\"io.github.shijianjs:ktjs-gsap:3.15.1-kt.1\")" }) },
            Row.NAME { add(overviewTexts.bind(HtmlTagName.a { textContent = ""; href = SOURCE_URL; opensInNewTab() }) { textContent = it.sourceLink }) },
        )

        val next = SectionBlock.NAME { show() }
        overviewTexts.bind(next.heading) { textContent = it.nextHeading }
        next.body.append(overviewTexts.bind(HtmlTagName.p()) { textContent = it.nextBody })

        body.append(purpose.root, coordinates.root, next.root)
        overviewTexts {
            val copy = it
            setTitle(copy.title)
            setSummary(copy.summary)
        }
    }

    companion object : OverviewPageDefaultReference() {

        private val overviewEnglish: OverviewTexts = OverviewTexts(
            i18nLang = Langs.EN,
            title = "Overview",
            summary = "A Kotlin/JS wrapper for gsap: typed tweens, timelines, eases and plugin state, " +
                "with no `JsAny` in the public API.",
            docsLink = "Documentation",
            sourceLink = "Source repository",
            apiLink = "API reference",
            purposeHeading = "What it wraps",
            body = "gsap takes plain objects: `gsap.to(el, { x: 280, duration: 1.4, ease: \"power2.out\" })`. " +
                "In Kotlin those objects would be `JsAny` literals; this wrapper models the same options as " +
                "declarations, so a misspelled property or a wrong value type fails at compile time instead " +
                "of doing nothing at runtime.",
            bullets = listOf(
                "TweenTarget — a DOM node, a selector or an array of either, typed.",
                "tweenVars { } and timelineVars { } — the option objects of `to` / `from` / `set` and of " +
                    "`timeline`.",
                "EaseLike, TweenValue, Position — the value types gsap accepts for `ease`, the animated " +
                    "properties and the start of a child animation.",
                "Timeline — `from`, `to`, `set` return the timeline itself, so children chain.",
            ),
            coordinatesHeading = "Coordinates",
            coordinatesNote = "The demo next to this site is built with the library itself, so every page " +
                "doubles as an integration test.",
            installLabel = "Gradle coordinate",
            nextHeading = "Reading order",
            nextBody = "The overview, then the animation page: a staggered timeline and a single tween whose " +
                "easing comes from a picker.",
        )
        private val overviewChinese: OverviewTexts = OverviewTexts(
            i18nLang = Langs.ZH_HANS,
            title = "概览",
            summary = "gsap 的 Kotlin/JS 封装：类型化的补间、时间线、缓动与插件状态，公开 API 里没有 `JsAny`。",
            docsLink = "使用文档",
            sourceLink = "源码仓库",
            apiLink = "API 文档",
            purposeHeading = "它封装了什么",
            body = "gsap 收的是普通对象：`gsap.to(el, { x: 280, duration: 1.4, ease: \"power2.out\" })`。" +
                "在 Kotlin 里这些对象只能写成 `JsAny` 字面量；这个封装把同一套选项变成声明，属性拼错或类型不对" +
                "在编译期就报错，而不是运行时静默失效。",
            bullets = listOf(
                "TweenTarget —— DOM 节点、选择器，或两者的数组，带类型。",
                "tweenVars { } 与 timelineVars { } —— `to` / `from` / `set` 与 `timeline` 的选项对象。",
                "EaseLike、TweenValue、Position —— gsap 接受的 `ease`、动画属性值与子动画起点的取值类型。",
                "Timeline —— `from` / `to` / `set` 返回时间线自身，子动画因此可以链式书写。",
            ),
            coordinatesHeading = "坐标",
            coordinatesNote = "这个站点旁边的 demo 本身就用这个库搭建，每页同时充当它的集成测试。",
            installLabel = "Gradle 坐标",
            nextHeading = "建议顺序",
            nextBody = "先看概览，再看动画页：一条带错开的时间线，和一条缓动取自下拉框的补间。",
        )
        private val overviewTexts: Translations<OverviewTexts> = Translations(overviewEnglish, overviewChinese)
    }
}
