package com.example.data.content

enum class ComparisonCategory(val label: String) {
    ALL("All"),
    FORM_FACTOR("Form Factor"),
    ACCESS_MODEL("Access Model"),
    CONSTRAINTS("Constraints")
}

data class StatMetric(
    val value: String,
    val label: String,
    val detail: String,
    val accent: StatAccent
)

enum class StatAccent { NAVY, AMBER, TEAL }

data class ComparisonRow(
    val dimension: String,
    val category: ComparisonCategory,
    val existingWcds: String,
    val zeroSeconds: String
)

data class PaperSection(
    val id: String,
    val number: String,
    val title: String,
    val readMinutes: Int,
    val paragraphs: List<String>,
    val callout: String? = null
)

data class OpenQuestion(
    val id: String,
    val code: String,
    val title: String,
    val tag: String,
    val summary: String,
    val researchNeed: String
)

data class DiagramBlockSpec(
    val id: String,
    val title: String,
    val shortSubtitle: String,
    val stageTag: String,
    val isAbstracted: Boolean,
    val roleSummary: String,
    val interfaceNote: String
)

data class TeamMember(
    val name: String,
    val initials: String,
    val credential: String,
    val focus: String,
    val bio: String
)

data class RoadmapMilestone(
    val phase: String,
    val title: String,
    val status: String,
    val detail: String
)

enum class SimScenario(
    val id: String,
    val label: String,
    val shortLabel: String,
    val isShockable: Boolean,
    val edgeLabel: String,
    val summary: String
) {
    NORMAL_SINUS(
        id = "normal",
        label = "Normal Sinus",
        shortLabel = "Sinus",
        isShockable = false,
        edgeLabel = "Non-Shockable (Simulated Inference)",
        summary = "Regular rhythm with stable oxygenation and minimal motion interference."
    ),
    ARTIFACT(
        id = "artifact",
        label = "Irregular / Motion Artifact",
        shortLabel = "Motion Artifact",
        isShockable = false,
        edgeLabel = "Artifact Gated — Non-Shockable (Simulated)",
        summary = "Transient baseline wander and high motion noise; pipeline suppresses false triggers."
    ),
    SHOCKABLE_VF(
        id = "vf",
        label = "Shockable VF (Simulated)",
        shortLabel = "Shockable VF",
        isShockable = true,
        edgeLabel = "Shockable Pattern Detected (Simulated Inference)",
        summary = "Chaotic high-frequency fibrillatory waveform with falling perfusion index triggers WARN stage."
    )
}

object ResQContent {
    val overviewStats = listOf(
        StatMetric(
            value = "4.5–6 Lakh",
            label = "Sudden Cardiac Deaths / yr",
            detail = "Estimated annual burden across India",
            accent = StatAccent.NAVY
        ),
        StatMetric(
            value = "1.3–9.8%",
            label = "Bystander CPR Rate",
            detail = "India range vs. AHA target of 62%",
            accent = StatAccent.AMBER
        ),
        StatMetric(
            value = "<10%",
            label = "OHCA Survival Rate",
            detail = "Survival to hospital discharge in India",
            accent = StatAccent.TEAL
        )
    )

    const val overviewProblemSummary =
        "Out-of-hospital cardiac arrest (OHCA) survival depends sharply on the interval between collapse and defibrillation. Public-access AEDs are used in fewer than 3% of arrests because they depend on a trained bystander recognizing the emergency, locating a nearby unit, and delivering pads in time. ZeroSeconds explores whether a compact sternal-mounted wearable concept could initiate autonomous monitoring, conscious-wearer override verification, and parallel emergency notification without requiring immediate bystander intervention."

    val comparisonRows = listOf(
        ComparisonRow(
            dimension = "Wearable Architecture",
            category = ComparisonCategory.FORM_FACTOR,
            existingWcds = "Full torso garment vest (ZOLL LifeVest, Kestra ASSURE) with separate belt-mounted monitor unit.",
            zeroSeconds = "Compact sternal-mounted patch concept designed to minimize harness bulk (abstracted layout)."
        ),
        ComparisonRow(
            dimension = "Electrode Placement",
            category = ComparisonCategory.FORM_FACTOR,
            existingWcds = "Multi-pad anterior-posterior harness positioned across chest and back.",
            zeroSeconds = "Sternal-mounted geometry — current-path efficiency remains an active research question."
        ),
        ComparisonRow(
            dimension = "Deployment Context",
            category = ComparisonCategory.ACCESS_MODEL,
            existingWcds = "Prescription-only bridge therapy following acute cardiac events with high clinical oversight.",
            zeroSeconds = "Proposed community-accessible concept targeting broader high-risk populations in LMIC settings."
        ),
        ComparisonRow(
            dimension = "Cost & Accessibility",
            category = ComparisonCategory.ACCESS_MODEL,
            existingWcds = "High recurring rental pricing structured around mature insurance reimbursement models.",
            zeroSeconds = "Explores lower-cost manufacturing pathways suitable for India and resource-constrained health systems."
        ),
        ComparisonRow(
            dimension = "Bystander Independence",
            category = ComparisonCategory.CONSTRAINTS,
            existingWcds = "Autonomous rhythm detection with audible/tactile alarm and conscious-wearer response buttons.",
            zeroSeconds = "On-body autonomous pipeline with 15s conscious override window and parallel EMS telemetry."
        ),
        ComparisonRow(
            dimension = "Validation & Evidence",
            category = ComparisonCategory.CONSTRAINTS,
            existingWcds = "Extensive clinical registries, peer-reviewed trials, and regulatory clearances.",
            zeroSeconds = "Pre-clinical conceptual paper and software simulation sandbox only; no clinical clearance."
        ),
        ComparisonRow(
            dimension = "Thermal & Energy Limits",
            category = ComparisonCategory.CONSTRAINTS,
            existingWcds = "Larger external pack accommodates higher stored energy reserves and serviceable batteries.",
            zeroSeconds = "Severe volume-to-energy density trade-off remains an unresolved physics and packaging challenge."
        )
    )

    val paperSections = listOf(
        PaperSection(
            id = "sec_abstract",
            number = "1",
            title = "Abstract",
            readMinutes = 2,
            paragraphs = listOf(
                "ZeroSeconds is a conceptual architecture developed under Project ResQ by two Grade 12 students examining bystander-independent intervention for out-of-hospital cardiac arrest (OHCA). In India, where sudden cardiac deaths are estimated at 4.5–6 lakh annually and bystander CPR rates span 1.3–9.8%, survival to hospital discharge remains below 10%.",
                "This public edition summarizes the clinical gap, outlines a four-stage on-body decision pipeline (WATCH / THINK / WARN / ACT), compares the proposal against existing wearable cardioverter-defibrillators (WCDs), and documents the unresolved engineering, clinical, and regulatory questions requiring expert critique."
            ),
            callout = "Public Abstracted Edition — Intended strictly for peer critique, mentorship outreach, and feasibility discussion."
        ),
        PaperSection(
            id = "sec_clinical_gap",
            number = "2",
            title = "Clinical Gap & The Bystander Bottleneck",
            readMinutes = 3,
            paragraphs = listOf(
                "Conventional automated external defibrillators (AEDs) are clinically effective when applied early, yet real-world utilization remains below 3% of OHCA events. The primary failure mode is not purely hardware efficacy—it is human and logistical availability.",
                "In unwitnessed arrests, nocturnal events, remote environments, or regions with low public CPR awareness (compared against the American Heart Association benchmark of 62% bystander CPR), an intervention that waits for another person to arrive loses critical time."
            )
        ),
        PaperSection(
            id = "sec_architecture",
            number = "3",
            title = "Four-Stage Architecture (WATCH / THINK / WARN / ACT)",
            readMinutes = 4,
            paragraphs = listOf(
                "WATCH — Continuous multi-modal on-body physiological sensing tracks cardiac rhythm proxies, perfusion trend indicators, heart rate variability, and wearer motion context without relying on cloud connectivity.",
                "THINK — An abstracted on-body decision core performs signal conditioning, motion-artifact gating, and simulated rhythm classification to differentiate organized sinus rhythms and movement noise from shockable arrest signatures.",
                "WARN — Prior to any discharge readiness, a mandatory 15-second human-override window alerts the wearer with multimodal cues so a conscious user can cancel the sequence immediately.",
                "ACT — If the sequence is not overridden, the architecture transitions to its gated discharge-ready state while dispatching a parallel, asynchronous EMS notification packet containing location and event timestamps."
            ),
            callout = "All classification and interlock stages execute locally on-body. External connectivity is reserved strictly for parallel emergency telemetry."
        ),
        PaperSection(
            id = "sec_positioning",
            number = "4",
            title = "Positioning vs. Existing Wearable Cardioverter-Defibrillators",
            readMinutes = 3,
            paragraphs = listOf(
                "Clinically validated WCD platforms such as the ZOLL LifeVest and Kestra ASSURE established the life-saving viability of wearable defibrillation. ZeroSeconds does not claim equivalence or superiority to cleared medical systems.",
                "Instead, Project ResQ explores whether rethinking physical ergonomics—toward a compact sternal-mounted form factor—and access economics could eventually reduce friction for wider populations, provided physics, safety, and efficacy constraints can be solved."
            )
        ),
        PaperSection(
            id = "sec_open_questions",
            number = "5",
            title = "Open Scientific & Engineering Questions",
            readMinutes = 3,
            paragraphs = listOf(
                "Moving from a conceptual paper to defensible biomedical research requires resolving five core unknowns: (a) defibrillation current-path geometry across a sternal-only footprint, (b) access to curated ventricular fibrillation datasets with realistic motion artifacts, (c) energy-density and thermal limits inside a wearable envelope, (d) regulatory sequencing under CDSCO and clinical trial ethics, and (e) sustainable LMIC manufacturing economics.",
                "We actively invite electrophysiologists, biomedical engineers, regulatory specialists, and signal-processing researchers to challenge these assumptions via the Critique workspace."
            )
        ),
        PaperSection(
            id = "sec_ip_notice",
            number = "6",
            title = "Intellectual Property & Abstraction Notice",
            readMinutes = 1,
            paragraphs = listOf(
                "Specific component selections, circuit topologies, board layouts, firmware detection thresholds, mechanical packaging dimensions, and proprietary bill-of-materials estimates are intentionally withheld from this public portal pending academic review and intellectual property protection.",
                "Abstracted diagrams represent functional responsibilities and safety interlocks only. Detailed technical documentation may be shared selectively with verified faculty advisors, clinicians, or institutional partners following formal collaboration agreement."
            )
        )
    )

    const val citationApa =
        "Mazumder, A. S., & Kumar, E. D. (2026). Project ResQ / ZeroSeconds: Concept paper for a bystander-independent sternal-mounted wearable defibrillator (Public Abstracted Edition, v1.0)."

    const val citationBibtex = """@techreport{projectresq2026zeroseconds,
  title={Project ResQ / ZeroSeconds: Concept Paper for a Bystander-Independent Sternal-Mounted Wearable Defibrillator},
  author={Mazumder, Abir Saidi and Kumar, E. Devansh},
  institution={Aster School (Student Research Initiative)},
  year={2026},
  note={Public Abstracted Edition — Simulation and Peer Critique Portal}
}"""

    val openQuestions = listOf(
        OpenQuestion(
            id = "q_vector",
            code = "OQ-01",
            title = "Electrode Vector Geometry for Sternal-Only Placement",
            tag = "Physics",
            summary = "Can a compact sternal footprint achieve sufficient myocardial current density without anterior-lateral spacing?",
            researchNeed = "Finite-element thoracic modeling and transthoracic impedance studies comparing candidate patch vectors."
        ),
        OpenQuestion(
            id = "q_data",
            code = "OQ-02",
            title = "Sourcing VF-Focused Training Data",
            tag = "Data",
            summary = "Public cardiac rhythm datasets heavily under-represent ambulatory ventricular fibrillation corrupted by real motion.",
            researchNeed = "Ethical access to curated hospital/EMS waveform registries and rigorous artifact-augmentation protocols."
        ),
        OpenQuestion(
            id = "q_power",
            code = "OQ-03",
            title = "Realistic Power Budget & Energy-Density Trade-Offs",
            tag = "Physics",
            summary = "Balancing multi-day continuous monitoring, high-voltage charge storage, and wearable mass remains a primary constraint.",
            researchNeed = "Trade-space analysis evaluating compact storage architectures, recharge cycles, and thermal dissipation."
        ),
        OpenQuestion(
            id = "q_regulatory",
            code = "OQ-04",
            title = "Regulatory Sequencing (CDSCO / Clinical Validation Path)",
            tag = "Regulatory",
            summary = "High-risk Class D / active implantable-equivalent safety expectations demand staged bench, animal, and clinical evidence.",
            researchNeed = "Mentorship on CDSCO medical device classification, IEC 60601 safety framing, and ISO 14971 risk files."
        ),
        OpenQuestion(
            id = "q_cost",
            code = "OQ-05",
            title = "Manufacturing Cost Model for LMIC Access",
            tag = "Cost",
            summary = "Achieving affordability in India without compromising single-fault safety margins or sterile electrode reliability.",
            researchNeed = "Reusable core vs. disposable adhesive patch lifecycle modeling and public-health procurement analysis."
        )
    )

    val critiqueTags = listOf("Physics", "Clinical", "Data", "Regulatory", "Cost")

    val diagramBlocks = listOf(
        DiagramBlockSpec(
            id = "blk_sensing",
            title = "Multi-Modal Sensing Layer",
            shortSubtitle = "Abstracted Bio-Signals",
            stageTag = "WATCH",
            isAbstracted = true,
            roleSummary = "Acquires continuous cardiac rhythm proxies, perfusion trend metrics, and wearer motion context for local artifact awareness.",
            interfaceNote = "Implementation details withheld — available upon formal collaboration."
        ),
        DiagramBlockSpec(
            id = "blk_conditioning",
            title = "Signal Conditioning",
            shortSubtitle = "Filtering & Gate Prep",
            stageTag = "WATCH / THINK",
            isAbstracted = true,
            roleSummary = "Isolates physiological signal bands from baseline drift, posture shifts, and ambient electrical interference before inference.",
            interfaceNote = "Implementation details withheld — available upon formal collaboration."
        ),
        DiagramBlockSpec(
            id = "blk_core",
            title = "On-Body Decision Core*",
            shortSubtitle = "Proprietary / Under Review",
            stageTag = "THINK",
            isAbstracted = true,
            roleSummary = "Executes local anomaly screening and rhythm classification without requiring cloud round-trips. Governs transition into the warning interlock.",
            interfaceNote = "Implementation details withheld — available upon formal collaboration."
        ),
        DiagramBlockSpec(
            id = "blk_override",
            title = "Human-Override Interface",
            shortSubtitle = "15s Safety Interlock",
            stageTag = "WARN",
            isAbstracted = false,
            roleSummary = "Provides unmistakable countdown warnings and a physical conscious-wearer cancellation interlock wired directly to block discharge triggering.",
            interfaceNote = "Conceptually open safety layer; tactile and acoustic UX undergoing review."
        ),
        DiagramBlockSpec(
            id = "blk_energy",
            title = "Energy Delivery Subsystem*",
            shortSubtitle = "Proprietary / Under Review",
            stageTag = "ACT",
            isAbstracted = true,
            roleSummary = "Manages isolated energy staging and controlled release strictly when both decision core and override interlock permit activation.",
            interfaceNote = "Implementation details withheld — available upon formal collaboration."
        ),
        DiagramBlockSpec(
            id = "blk_electrodes",
            title = "Patch Electrodes",
            shortSubtitle = "Sternal Contact Interface",
            stageTag = "ACT",
            isAbstracted = true,
            roleSummary = "Couples sensing and therapeutic energy across skin contact surfaces. Geometry and current-path optimization are open research questions.",
            interfaceNote = "Implementation details withheld — available upon formal collaboration."
        ),
        DiagramBlockSpec(
            id = "blk_telemetry",
            title = "Parallel EMS Telemetry",
            shortSubtitle = "Asynchronous Alert Link",
            stageTag = "ACT (PARALLEL)",
            isAbstracted = false,
            roleSummary = "Transmits encrypted emergency dispatch payloads (location and timestamp) in parallel without blocking on-body decision execution.",
            interfaceNote = "Connectivity is optional for detection and used strictly for external alerting."
        )
    )

    val teamMembers = listOf(
        TeamMember(
            name = "Abir Saidi Mazumder",
            initials = "AS",
            credential = "Grade 12, Aster School",
            focus = "Finance, Technology & Strategy",
            bio = "Leads access economics, stakeholder outreach, regulatory framing, and public-health deployment strategy for Project ResQ."
        ),
        TeamMember(
            name = "E. Devansh Kumar",
            initials = "ED",
            credential = "Grade 12, Aster School",
            focus = "Software Systems & Bioinstrumentation",
            bio = "Leads conceptual architecture, simulation tooling, signal-pipeline modeling, and abstracted engineering documentation."
        )
    )

    val roadmapMilestones = listOf(
        RoadmapMilestone(
            phase = "Phase 01",
            title = "Concept Paper & Simulation Sandbox",
            status = "Active",
            detail = "Public abstracted framework, interactive telemetry sandbox, and structured open-question critique collection."
        ),
        RoadmapMilestone(
            phase = "Phase 02",
            title = "Expert Peer Review & Modeling",
            status = "Next",
            detail = "Consult clinicians and physicists on sternal vector geometry, power feasibility, and dataset partnerships."
        ),
        RoadmapMilestone(
            phase = "Phase 03",
            title = "Pre-Clinical Feasibility & Safety Files",
            status = "Future",
            detail = "Formal risk modeling, bench-level non-clinical validation, and guidance on ethics/regulatory sequencing."
        )
    )

    val interestOptions = listOf(
        "Academic Critique",
        "Clinical Review",
        "Request Full Technical Brief (NDA)",
        "Signal & Data Collaboration",
        "General Inquiry"
    )
}
