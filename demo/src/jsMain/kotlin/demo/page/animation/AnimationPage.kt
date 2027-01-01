package demo.page.animation

import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.page.ink
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.invoke
import io.github.shijianjs.ktjs.gsap.core.EaseLike
import io.github.shijianjs.ktjs.gsap.core.Position
import io.github.shijianjs.ktjs.gsap.core.TweenTarget
import io.github.shijianjs.ktjs.gsap.core.TweenValue
import io.github.shijianjs.ktjs.gsap.gsap
import io.github.shijianjs.ktjs.gsap.timelineVars
import io.github.shijianjs.ktjs.gsap.tweenVars
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.select.SelectElement
import io.github.shijianjs.ktjs.vaadin.select.SelectEvents
import io.github.shijianjs.ktjs.vaadin.select.SelectItemData
import io.github.shijianjs.ktjs.vaadin.select.SelectVariants
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import js.objects.unsafeJso
import web.cssom.number
import web.dom.clickEvent
import web.events.addEventHandler
import web.events.addHandler
import web.html.HtmlTagName

/**
 * The animation page: both examples on one page, because they are one story — the timeline builds
 * children, the tween takes one value from a picker.
 *
 * The nodes are fields and the animations are built once; a language switch only rewrites text, so a
 * running or finished animation keeps its position while the copy changes.
 */
internal class AnimationPage : DemoPage() {

    private val boxes: List<Box> = (1..5).map { index -> Box.NAME { show(index) } }

    private val timelineStage: Stage = Stage.NAME().apply { boxes.forEach { append(it) } }

    private val easingStage: Stage = Stage.NAME()

    private val dotElement: Dot = Dot.NAME()

    private val timelinePlay = VaadinTagName.button()

    private val timelineReset = VaadinTagName.button()

    private val easingPlay = VaadinTagName.button()

    private val easingSelect: SelectElement = VaadinTagName.select {
        value = EASINGS.first()
        items = EASINGS.map { name ->
            unsafeJso<SelectItemData> {
                label = name
                value = name
            }
        }.toTypedArray()
    }.addTheme(SelectVariants.small, SelectVariants.labelAside)

    /** The easing the select last reported, so its initial `value-changed` does not start the tween. */
    private var seenEasing: String? = EASINGS.first()

    /**
     * The staggered timeline; built once, restarted by the Play button.
     *
     * `immediateRender = false` keeps the boxes at their resting state: without it a paused `from()`
     * writes the start values as soon as the timeline is built, and the stage is empty until the first
     * click.
     */
    private val timeline = gsap.timeline(timelineVars { paused = true }).apply {
        boxes.forEachIndexed { index, each ->
            from(
                TweenTarget(each.target()),
                tweenVars {
                    y = TweenValue(120.0)
                    opacity = TweenValue(0.0)
                    duration = 0.5
                    ease = EaseLike("back.out")
                    immediateRender = false
                },
                Position(index * 0.15),
            )
        }
    }

    init {
        animationTexts.bind(timelinePlay) { textContent = it.play }
        animationTexts.bind(timelineReset) { textContent = it.reset }
        animationTexts.bind(easingPlay) { textContent = it.play }
        animationTexts.bind(easingSelect) { label = it.easingLabel }

        // The snippet next to the timeline: the same call the page makes, so the page shows both the
        // result and the API that produced it.
        val timelineSnippet = HtmlTagName.code { ink(); textContent = "gsap.timeline(timelineVars { paused = true }).apply { " +
                "from(target, tweenVars { y = …; opacity = 0.0 }, Position(i * 0.15)) }" }

        val timelineSection = SectionBlock.NAME { show() }
        animationTexts.bind(timelineSection.heading) { textContent = it.timelineHeading }
        animationTexts.bind(timelineSection.hint) { textContent = it.timelineHint }
        timelineSection.body.append(Row.NAME { add(timelinePlay, timelineReset) }, timelineStage, timelineSnippet)

        val easingSection = SectionBlock.NAME { show() }
        animationTexts.bind(easingSection.heading) { textContent = it.easingHeading }
        animationTexts.bind(easingSection.hint) { textContent = it.easingHint }
        easingSection.body.append(Row.NAME { add(easingSelect, easingPlay) }, easingStage)

        attachDot()

        body.append(timelineSection.root, easingSection.root)

        timelinePlay.clickEvent.addHandler {
            resetBoxes()
            timeline.restart(null, null)
        }
        timelineReset.clickEvent.addHandler {
            timeline.pause(null, null)
            resetBoxes()
        }
        easingPlay.clickEvent.addHandler { playDot() }
        // The Vaadin select's value is exactly the `ease` name gsap takes; its value-changed event also
        // fires once while the element initialises, so a change from the initial easing is what plays.
        easingSelect.addEventHandler(SelectEvents.valueChanged) {
            val chosen = easingSelect.value
            if (chosen != seenEasing) {
                seenEasing = chosen
                playDot()
            }
        }
        animationTexts {
            val copy = it
            setTitle(copy.title)
            setSummary(copy.summary)
        }
    }

    /** The dot sits on the stage from the first paint; playing only restarts its position. */
    private fun attachDot() {
        easingStage.append(dotElement)
    }

    private fun resetBoxes() {
        boxes.forEach { each ->
            each.style.removeProperty("transform")
            each.inlineStyle.opacity = number(1.0)
        }
    }

    private fun playDot() {
        // `fromTo` instead of `to`: after the first run gsap keeps the dot at the end of its travel,
        // so a second `to` would move from 520 px to 520 px and look dead. Stating the start value
        // makes every Play (and every easing change) replay the whole travel.
        dotElement.style.removeProperty("transform")
        gsap.fromTo(
            dotElement.target(),
            tweenVars { x = TweenValue(0.0) },
            tweenVars {
                x = TweenValue(DOT_TRAVEL)
                duration = 1.4
                ease = EaseLike(easingSelect.value)
            },
        )
    }

    companion object : AnimationPageDefaultReference() {

        private val animationEnglish: AnimationTexts = AnimationTexts(
            i18nLang = Langs.EN,
            title = "Animation",
            summary = "Two real gsap animations created through the Kotlin/JS wrapper: a timeline with " +
                "staggered children, and one tween whose easing comes from the picker.",
            timelineHeading = "Timeline with a stagger",
            timelineHint = "Each box starts 150 ms after the previous one, on a timeline built once at start-up.",
            easingHeading = "Single tween, easing from the picker",
            easingHint = "Choosing an easing plays the same tween again with the chosen curve.",
            play = "Play",
            reset = "Reset",
            easingLabel = "Easing",
        )
        private val animationChinese: AnimationTexts = AnimationTexts(
            i18nLang = Langs.ZH_HANS,
            title = "动画",
            summary = "两条通过 Kotlin/JS wrapper 创建的真实 gsap 动画：一条带错开子项的时间线，" +
                "以及一条缓动取自下拉框的补间。",
            timelineHeading = "带错开的时间线",
            timelineHint = "每个方块比前一个晚 150 毫秒入场，时间线在启动时构建一次。",
            easingHeading = "单条补间，缓动取自下拉框",
            easingHint = "换一个缓动会按所选曲线重新播放同一条补间。",
            play = "播放",
            reset = "重置",
            easingLabel = "缓动",
        )
        private val animationTexts: Translations<AnimationTexts> = Translations(animationEnglish, animationChinese)
        /** The easing names the demo offers; all of them ship with `gsap`. */
        private val EASINGS: List<String> =
            listOf("power2.out", "back.out", "elastic.out", "bounce.out", "circ.out")
        /** The dot travels this far, leaving it inside the 640 px board with room to spare. */
        private const val DOT_TRAVEL: Double = 520.0
    }
}
