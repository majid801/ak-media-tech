package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.Web
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.AmberSignal
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSignal
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.VividMagenta

data class ServiceItem(
    val id: String,
    val title: String,
    val shortTag: String,
    val summary: String,
    val description: String,
    val features: List<String>,
    val benefits: List<String>,
    val workflowSteps: List<String>,
    val relatedIds: List<String>,
    val accent: Color,
    val icon: ImageVector,
)

data class TechLabItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val focusAreas: List<String>,
    val accent: Color,
    val icon: ImageVector,
)

data class CourseTemplate(
    val key: String,
    val title: String,
    val modes: List<String>,
    val summary: String,
    val curriculumTopics: List<String>,
    val outcomes: List<String>,
    val feeNote: String,
    val durationNote: String,
    val accent: Color,
    val icon: ImageVector,
)

data class DemoShowcaseItem(
    val id: String,
    val title: String,
    val categoryCode: String,
    val categoryLabel: String,
    val section: String, // STUDENT_PROJECT, PORTFOLIO, CREATIVE_STUDIO
    val difficulty: String,
    val description: String,
    val isSampleDemo: Boolean = true,
    val accent: Color,
)

data class FaqEntry(
    val question: String,
    val answer: String,
)

/**
 * Verified business information extracted strictly from the AK Media Tech poster
 * and user brief. No prices, fees, durations, awards, histories, reviews, or
 * client metrics are fabricated.
 */
object CompanyData {
    const val COMPANY_NAME = "AK Media Tech"
    const val SYSTEM_CODE = "TECHVERSE 001"
    const val TAGLINE = "Media & Beyond..."
    const val SLOGAN = "CREATE | EDIT | SHARE"
    const val SECONDARY_TAGLINE = "Dream • Create • Inspire"
    const val HERO_HEADLINE = "WHERE TECHNOLOGY MEETS CREATIVITY."
    const val HERO_SUBTITLE =
        "Explore artificial intelligence, digital media, software development, immersive technology, and education."

    const val PHONE_DISPLAY = "+91 8848320160"
    const val PHONE_RAW = "+918848320160"
    const val WHATSAPP_URL = "https://wa.me/918848320160"

    const val ADDRESS_LINE_1 = "Aliya Manzil, Railway Colony Road No. 1"
    const val ADDRESS_LINE_2 = "Near Bhuvaneshwari School, Pandurangapuram"
    const val ADDRESS_LINE_3 = "Ballepalli, Khammam, Telangana, India — 507002"
    const val FULL_ADDRESS = "$ADDRESS_LINE_1, $ADDRESS_LINE_2, $ADDRESS_LINE_3"

    const val ADMIN_BOOTSTRAP_EMAIL = "smaajid49@gmail.com"

    val VISION_TEXT =
        "To connect creative digital media with practical emerging technology and accessible learning in Khammam and beyond."
    val MISSION_TEXT =
        "Deliver thoughtful video, web, app, and AI services while equipping students and creators through hands-on labs, courses, and innovation projects."

    val SERVICES: List<ServiceItem> = listOf(
        ServiceItem(
            id = "video_editing",
            title = "Video Editing",
            shortTag = "POST-PRODUCTION",
            summary = "Polished video edits, pacing, transitions, and storytelling for digital platforms.",
            description = "End-to-end video editing tailored for creators, businesses, and educational content—focusing on clean cuts, visual flow, and share-ready formatting.",
            features = listOf(
                "Short-form & long-form edit assembly",
                "Clean audio balancing & subtitle pacing",
                "Motion titles, overlays & transitions",
                "Multi-platform export formatting",
            ),
            benefits = listOf(
                "Save production time with streamlined post-production",
                "Consistent brand visuals across social channels",
                "Engaging storytelling built for viewer retention",
            ),
            workflowSteps = listOf(
                "01. Share footage & creative brief",
                "02. Story assembly & rough cut review",
                "03. Visual polish, audio & revisions",
                "04. Final export ready to share",
            ),
            relatedIds = listOf("youtube_creation", "ai_solutions"),
            accent = NeonPurple,
            icon = Icons.Rounded.MovieCreation,
        ),
        ServiceItem(
            id = "youtube_creation",
            title = "YouTube Creation",
            shortTag = "CHANNEL GROWTH",
            summary = "Creative support from video concept and editing through publishing readiness.",
            description = "Structured YouTube content creation helping aspiring creators and local brands plan, produce, edit, and present compelling channel videos.",
            features = listOf(
                "Content planning & video structuring",
                "Creator-focused editing & pacing",
                "Presentation & thumbnail concept guidance",
                "Publishing workflow support",
            ),
            benefits = listOf(
                "Consistent output without production overwhelm",
                "Sharper visual identity for your channel",
                "Smooth pathway from idea to published video",
            ),
            workflowSteps = listOf(
                "01. Channel goals & topic discussion",
                "02. Production & editing checklist",
                "03. Edit polish & visual packaging",
                "04. Review & publish-ready delivery",
            ),
            relatedIds = listOf("video_editing", "web_design"),
            accent = VividMagenta,
            icon = Icons.Rounded.PlayCircle,
        ),
        ServiceItem(
            id = "web_design",
            title = "Web Design",
            shortTag = "DIGITAL PRESENCE",
            summary = "Modern, responsive websites crafted for businesses, portfolios, and ideas.",
            description = "Clean, mobile-friendly web design focused on clear messaging, modern layouts, and responsive experiences across phones, tablets, and desktops.",
            features = listOf(
                "Responsive mobile & desktop layouts",
                "Modern brand-aligned UI styling",
                "Clear contact & enquiry workflows",
                "Structured multi-section architecture",
            ),
            benefits = listOf(
                "Professional online home for your brand",
                "Easy discovery of services on any screen",
                "Direct connection to WhatsApp & enquiries",
            ),
            workflowSteps = listOf(
                "01. Requirements & content gathering",
                "02. Layout & visual design direction",
                "03. Responsive build & review",
                "04. Launch guidance & handover",
            ),
            relatedIds = listOf("app_development", "ai_solutions"),
            accent = NeonCyan,
            icon = Icons.Rounded.Language,
        ),
        ServiceItem(
            id = "app_development",
            title = "App Development",
            shortTag = "MOBILE APPS",
            summary = "Purpose-built mobile applications turning concepts into usable software.",
            description = "Custom application development focused on usability, clean modern interfaces, and practical workflows for businesses, learners, and creators.",
            features = listOf(
                "Android-first interface architecture",
                "Modern Material 3 user experience",
                "Enquiry & interactive workflow design",
                "Structured feature planning",
            ),
            benefits = listOf(
                "Put your service directly in customers' hands",
                "Streamlined mobile interaction flows",
                "Scalable foundation for future updates",
            ),
            workflowSteps = listOf(
                "01. Discovery & feature scoping",
                "02. Screen flow & UI design",
                "03. Iterative development & testing",
                "04. Delivery & walkthrough",
            ),
            relatedIds = listOf("web_design", "ai_solutions"),
            accent = AmberSignal,
            icon = Icons.Rounded.PhoneAndroid,
        ),
        ServiceItem(
            id = "ai_solutions",
            title = "AI Solutions",
            shortTag = "APPLIED AI",
            summary = "Practical AI workflows, creative tooling, and intelligent digital concepts.",
            description = "Explore applied artificial intelligence tailored to media creation, student innovation, automation ideas, and smarter digital experiences.",
            features = listOf(
                "AI-assisted media & video workflows",
                "Interactive AI assistant integration concepts",
                "Student AI & robotics project guidance",
                "Custom automation discovery",
            ),
            benefits = listOf(
                "Adopt modern AI tools without guesswork",
                "Speed up creative and everyday workflows",
                "Bridge learning and real-world experimentation",
            ),
            workflowSteps = listOf(
                "01. Identify workflow goal or problem",
                "02. Explore practical AI approach",
                "03. Prototype & validate output",
                "04. Refine & share guidance",
            ),
            relatedIds = listOf("video_editing", "app_development"),
            accent = ElectricBlue,
            icon = Icons.Rounded.AutoAwesome,
        ),
    )

    val TECH_LABS: List<TechLabItem> = listOf(
        TechLabItem(
            id = "ai_lab",
            title = "AI Lab",
            subtitle = "ARTIFICIAL INTELLIGENCE",
            description = "Hands-on exploration of AI tools, generative workflows, assistant design, and student AI concepts.",
            focusAreas = listOf("AI Creative Tools", "Smart Assistants", "Applied AI Concepts"),
            accent = ElectricBlue,
            icon = Icons.Rounded.AutoAwesome,
        ),
        TechLabItem(
            id = "ar_vr_lab",
            title = "AR & VR Lab",
            subtitle = "IMMERSIVE TECH",
            description = "Explore augmented and virtual reality concepts, spatial storytelling, and interactive 3D experiences.",
            focusAreas = listOf("Augmented Reality", "Virtual Environments", "Spatial Design"),
            accent = VividMagenta,
            icon = Icons.Rounded.ViewInAr,
        ),
        TechLabItem(
            id = "game_dev",
            title = "Game Development",
            subtitle = "INTERACTIVE WORLDS",
            description = "Discover game logic, interactive storytelling, visual world-building, and prototype creation.",
            focusAreas = listOf("Game Mechanics", "Interactive Scenes", "Creative Prototyping"),
            accent = AmberSignal,
            icon = Icons.Rounded.SportsEsports,
        ),
        TechLabItem(
            id = "website_making",
            title = "Website Making",
            subtitle = "WEB ENGINEERING",
            description = "Learn and build clean, responsive websites from page structure and design to interactive flows.",
            focusAreas = listOf("Responsive Layouts", "UI Structure", "Modern Web Basics"),
            accent = NeonCyan,
            icon = Icons.Rounded.Web,
        ),
        TechLabItem(
            id = "apps_making",
            title = "Apps Making",
            subtitle = "APP ENGINEERING",
            description = "Turn practical ideas into structured mobile apps with intuitive navigation and user-friendly screens.",
            focusAreas = listOf("Mobile UI Flow", "Screen Navigation", "Project Prototyping"),
            accent = EmeraldSignal,
            icon = Icons.Rounded.Code,
        ),
    )

    val COURSES: List<CourseTemplate> = listOf(
        CourseTemplate(
            key = "ai_video_making",
            title = "AI Video Making Course",
            modes = listOf("Enquire for mode"),
            summary = "Practical introduction to creating, editing, and shaping engaging videos using modern AI-assisted tools and workflows.",
            curriculumTopics = listOf(
                "Creative concept & script structuring",
                "AI-assisted visual & media generation concepts",
                "Video editing workflow & pacing",
                "Exporting and sharing across platforms",
            ),
            outcomes = listOf(
                "Understand end-to-end AI-assisted video workflows",
                "Create structured media concepts ready for editing",
                "Build confidence producing digital video content",
            ),
            feeNote = "Contact AK Media Tech for current fee details",
            durationNote = "Schedule & duration configurable by admin",
            accent = NeonPurple,
            icon = Icons.Rounded.MovieCreation,
        ),
        CourseTemplate(
            key = "spoken_english",
            title = "Spoken English Classes",
            modes = listOf("Online", "Offline"),
            summary = "Supportive spoken English training available in both Online and Offline modes to build everyday communication confidence.",
            curriculumTopics = listOf(
                "Everyday conversation & clarity",
                "Confidence building & listening skills",
                "Practical vocabulary & sentence flow",
                "Interactive speaking practice",
            ),
            outcomes = listOf(
                "Speak more comfortably in daily and academic settings",
                "Choose flexible Online or Offline Khammam sessions",
                "Strengthen practical presentation confidence",
            ),
            feeNote = "Contact AK Media Tech for current fee details",
            durationNote = "Online & Offline batch timings configurable",
            accent = AmberSignal,
            icon = Icons.Rounded.RecordVoiceOver,
        ),
    )

    val STUDENT_PROJECT_CATEGORIES = listOf(
        TechLabItem(
            id = "ai_robotics",
            title = "AI Robotic Projects for Students",
            subtitle = "ROBOTICS & AI",
            description = "Educational AI and robotics project support designed to help students learn, build, and demonstrate ideas confidently.",
            focusAreas = listOf("Concept Guidance", "Prototype Builds", "Demonstration Prep"),
            accent = VividMagenta,
            icon = Icons.Rounded.SmartToy,
        ),
        TechLabItem(
            id = "science_experiments",
            title = "Ready-Made Science Experiment Projects",
            subtitle = "SCIENCE EXHIBITIONS",
            description = "Ready-made student science experiment models and concept support suited for school learning and exhibitions.",
            focusAreas = listOf("Ready-Made Models", "Clear Explanations", "School Exhibition Prep"),
            accent = NeonCyan,
            icon = Icons.Rounded.Science,
        ),
    )

    val SAMPLE_DEMOS: List<DemoShowcaseItem> = listOf(
        DemoShowcaseItem(
            id = "demo_robot_01",
            title = "Smart Obstacle-Aware Mini Bot",
            categoryCode = "AI_ROBOTICS",
            categoryLabel = "AI Robotics",
            section = "STUDENT_PROJECT",
            difficulty = "INTERMEDIATE",
            description = "Sample concept demonstration illustrating an educational sensor-guided robot project for student exhibitions.",
            accent = VividMagenta,
        ),
        DemoShowcaseItem(
            id = "demo_science_01",
            title = "Interactive Energy Demo Kit",
            categoryCode = "SCIENCE_EXPERIMENT",
            categoryLabel = "Science Experiment",
            section = "STUDENT_PROJECT",
            difficulty = "BEGINNER",
            description = "Sample demonstration concept representing a classroom-ready science exhibition model. Request actual availability via enquiry.",
            accent = NeonCyan,
        ),
        DemoShowcaseItem(
            id = "demo_video_01",
            title = "Cinematic Reel Sequence",
            categoryCode = "VIDEO_EDITING",
            categoryLabel = "Video Editing",
            section = "CREATIVE_STUDIO",
            difficulty = "CUSTOM",
            description = "Sample portfolio placeholder highlighting short-form pacing, titles, and color mood direction.",
            accent = NeonPurple,
        ),
        DemoShowcaseItem(
            id = "demo_youtube_01",
            title = "Creator Episode Package",
            categoryCode = "YOUTUBE",
            categoryLabel = "YouTube Creation",
            section = "CREATIVE_STUDIO",
            difficulty = "CUSTOM",
            description = "Sample demonstration layout for an edited YouTube feature with intros, overlays, and call-to-action polish.",
            accent = VividMagenta,
        ),
        DemoShowcaseItem(
            id = "demo_web_01",
            title = "Local Business Responsive Portal",
            categoryCode = "WEB_DESIGN",
            categoryLabel = "Web Design",
            section = "PORTFOLIO",
            difficulty = "CUSTOM",
            description = "Sample concept showcase demonstrating mobile-first web layout and direct enquiry conversion.",
            accent = NeonCyan,
        ),
        DemoShowcaseItem(
            id = "demo_app_01",
            title = "Service Booking Companion App",
            categoryCode = "APP_DEV",
            categoryLabel = "App Development",
            section = "PORTFOLIO",
            difficulty = "CUSTOM",
            description = "Sample concept preview representing a modern Material 3 Android companion application.",
            accent = AmberSignal,
        ),
        DemoShowcaseItem(
            id = "demo_arvr_01",
            title = "Spatial Showcase Concept",
            categoryCode = "AR_VR",
            categoryLabel = "AR & VR Lab",
            section = "PORTFOLIO",
            difficulty = "ADVANCED",
            description = "Sample immersive technology demo preview exploring interactive 3D presentation concepts.",
            accent = ElectricBlue,
        ),
    )

    val FAQ_ITEMS: List<FaqEntry> = listOf(
        FaqEntry(
            question = "How can I contact AK Media Tech?",
            answer = "Call or message us on WhatsApp at $PHONE_DISPLAY, or visit us at $FULL_ADDRESS. You can also submit an enquiry right inside the app.",
        ),
        FaqEntry(
            question = "What services do you offer?",
            answer = "Video Editing, YouTube Creation, Web Design, App Development, and AI Solutions.",
        ),
        FaqEntry(
            question = "Are Spoken English classes available online?",
            answer = "Yes! Spoken English Classes are available in both Online and Offline modes.",
        ),
        FaqEntry(
            question = "Where are course fees and durations listed?",
            answer = "Fees and batch durations are configurable directly by the AK Media Tech administrator and are not guessed by this app. Submit a quick enquiry or message us on WhatsApp for exact current details.",
        ),
        FaqEntry(
            question = "Do you help with school robotics and science projects?",
            answer = "Yes! We offer both AI Robotic Projects for Students and Ready-Made Science Experiment Projects for Students.",
        ),
    )
}
