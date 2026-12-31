package com.example.data

data class CalisthenicsSkill(
    val id: String,
    val name: String,
    val tagline: String,
    val targetMuscles: String,
    val difficulty: String,
    val starterGoal: String,
    val progressions: List<String>,
    val formCues: List<String>,
    val commonMistake: String,
    val breathingTip: String,
)

data class ExerciseSuggestion(
    val name: String,
    val focusArea: FocusArea,
    val equipment: String,
    val setsReps: String,
    val whyTryIt: String,
    val cue: String,
    val difficulty: String,
)

object CalisthenicsCatalog {
    val foundations: List<CalisthenicsSkill> = listOf(
        CalisthenicsSkill(
            id = "pushup",
            name = "Push-Ups",
            tagline = "The king of upper-body pushing strength",
            targetMuscles = "Chest • Triceps • Front Delts • Core",
            difficulty = "Beginner",
            starterGoal = "3 × 8–12 clean reps",
            progressions = listOf(
                "Wall Push-Ups",
                "Incline Push-Ups (bench/couch)",
                "Knee Push-Ups (full lockout)",
                "Standard Push-Ups",
                "Diamond Push-Ups",
                "Archer Push-Ups"
            ),
            formCues = listOf(
                "Screw your hands into the floor so elbows track ~45° from your torso.",
                "Squeeze glutes and brace abs so hips never sag or pike up.",
                "Lower chest to a fist's distance above the floor, pause 1 second.",
                "Push all the way up until shoulder blades spread (protract) at the top."
            ),
            commonMistake = "Flaring elbows straight out to 90° and rushing half-reps.",
            breathingTip = "Inhale steadily on the way down; exhale sharply as you press up."
        ),
        CalisthenicsSkill(
            id = "pullup",
            name = "Pull-Ups",
            tagline = "Build a powerful V-taper back with zero weights",
            targetMuscles = "Lats • Biceps • Mid-Back • Grip",
            difficulty = "Beginner → Int.",
            starterGoal = "3 × 5 slow negatives or 3×3 strict",
            progressions = listOf(
                "Passive Dead Hangs (30–45s)",
                "Scapular Pull-Ups (shoulders down)",
                "Slow Negative Pull-Ups (4–5s lower)",
                "Band-Assisted Pull-Ups",
                "Strict Chin-Over-Bar Pull-Ups",
                "Chest-to-Bar Pull-Ups"
            ),
            formCues = listOf(
                "Start from a full dead hang with active grip slightly wider than shoulders.",
                "Initiate every rep by pulling shoulders down and back away from your ears.",
                "Drive elbows straight down toward your ribs—think 'chest to bar'.",
                "Control the entire descent all the way to straight arms."
            ),
            commonMistake = "Using momentum/kipping or stopping halfway before arm lockout.",
            breathingTip = "Exhale strongly pulling up; inhale smoothly as you lower."
        ),
        CalisthenicsSkill(
            id = "squat",
            name = "Bodyweight Squats",
            tagline = "Bulletproof legs, ankles & hip mobility",
            targetMuscles = "Quads • Glutes • Hamstrings • Core",
            difficulty = "Beginner",
            starterGoal = "3 × 15–20 deep reps",
            progressions = listOf(
                "Box / Chair Squats",
                "Deep Bodyweight Squats",
                "Pause Squats (3s at bottom)",
                "Split Squats",
                "Bulgarian Split Squats",
                "Assisted Pistol Squats"
            ),
            formCues = listOf(
                "Stand shoulder-width apart with toes angled slightly out (15–30°).",
                "Keep all three points of each foot glued down: big toe, pinky toe, heel.",
                "Sit hips back and down until hip crease drops below knees.",
                "Push the floor apart with your feet as you stand tall."
            ),
            commonMistake = "Letting knees collapse inward or heels lift off the floor.",
            breathingTip = "Deep brace breath at the top, hold through the bottom, exhale driving up."
        ),
        CalisthenicsSkill(
            id = "plank",
            name = "Plank & Hollow Hold",
            tagline = "The secret core skill behind every calisthenics move",
            targetMuscles = "Abs • Obliques • Lower Back • Glutes",
            difficulty = "Beginner",
            starterGoal = "3 × 30–45 sec rock-solid holds",
            progressions = listOf(
                "Forearm Plank",
                "RKC High-Tension Plank",
                "Side Plank (left & right)",
                "Tuck Hollow Hold",
                "Single-Leg Hollow Hold",
                "Full Hollow Body Hold"
            ),
            formCues = listOf(
                "Tuck your tailbone under (posterior pelvic tilt) to flatten your lower back.",
                "Pull elbows toward your toes mentally without moving them.",
                "Keep neck neutral looking straight between your hands.",
                "For hollow holds, glue your entire lower back into the mat."
            ),
            commonMistake = "Letting the lower back arch while holding past fatigue.",
            breathingTip = "Short controlled breaths behind a braced core—never hold your breath."
        ),
        CalisthenicsSkill(
            id = "dips",
            name = "Parallel Bar Dips",
            tagline = "Heavy triceps & lower chest builder using bodyweight",
            targetMuscles = "Triceps • Chest • Front Shoulders",
            difficulty = "Intermediate",
            starterGoal = "3 × 6–10 controlled reps",
            progressions = listOf(
                "Straight-Arm Support Hold (30s)",
                "Bent-Knee Bench Dips",
                "Slow Negative Bar Dips",
                "Band-Assisted Bar Dips",
                "Full Parallel Bar Dips",
                "Ring Dips"
            ),
            formCues = listOf(
                "Press shoulders firmly down before bending your elbows.",
                "Lean torso slightly forward for chest focus, stay upright for triceps.",
                "Lower until shoulders drop slightly below elbows—no deeper than comfort.",
                "Drive smoothly to full elbow lockout without shrugging."
            ),
            commonMistake = "Shrugging shoulders up into your ears at the bottom.",
            breathingTip = "Inhale lowering smoothly; exhale sharply through the sticking point."
        ),
        CalisthenicsSkill(
            id = "lsit",
            name = "L-Sit Basics",
            tagline = "Gymnastic core compression & shoulder stability",
            targetMuscles = "Hip Flexors • Core • Triceps • Lats",
            difficulty = "Intermediate",
            starterGoal = "4 × 10–15 sec tuck holds",
            progressions = listOf(
                "Seated Leg Lifts (on floor)",
                "Support Hold with Shrug-Downs",
                "Foot-Assisted Tuck Hold",
                "Full Tuck L-Sit",
                "One-Leg Extended L-Sit",
                "Full Parallel L-Sit"
            ),
            formCues = listOf(
                "Push straight arms down hard into parallettes or floor to lift hips.",
                "Keep chest proud and shoulder blades depressed away from ears.",
                "Pull knees tightly to chest first before attempting straight legs.",
                "Start with 5 short quality sets instead of one shaky max hold."
            ),
            commonMistake = "Bending the elbows or rounding the shoulders backward.",
            breathingTip = "Keep calm shallow diaphragmatic breaths while maintaining tension."
        )
    )

    val starterExerciseSuggestions: List<ExerciseSuggestion> = listOf(
        ExerciseSuggestion(
            name = "Tempo Deficit Push-Ups",
            focusArea = FocusArea.CHEST_TRICEPS,
            equipment = "Two books / dumbbells",
            setsReps = "3 × 8–10 (3s down)",
            whyTryIt = "Adds extra chest stretch and time under tension without needing heavier weights.",
            cue = "Lower for 3 full seconds past hand level, then explode up.",
            difficulty = "Intermediate"
        ),
        ExerciseSuggestion(
            name = "Australian Inverted Rows",
            focusArea = FocusArea.BACK_BICEPS,
            equipment = "Low bar / rings / sturdy table",
            setsReps = "4 × 10–12",
            whyTryIt = "Fastest horizontal pull builder to unlock your first strict pull-up.",
            cue = "Keep body straight like a plank and squeeze shoulder blades 1s at top.",
            difficulty = "Beginner"
        ),
        ExerciseSuggestion(
            name = "Cossack Lateral Squats",
            focusArea = FocusArea.LEGS_GLUTES,
            equipment = "Bodyweight",
            setsReps = "3 × 8 each side",
            whyTryIt = "Builds single-leg strength while unlocking tight hips and inner thighs.",
            cue = "Keep trailing heel flat and opposite toes pointed toward the ceiling.",
            difficulty = "Intermediate"
        ),
        ExerciseSuggestion(
            name = "Dead Bug Core Presses",
            focusArea = FocusArea.SHOULDERS_ABS,
            equipment = "Mat / Floor",
            setsReps = "3 × 10 each side",
            whyTryIt = "Teaches rock-solid core bracing that protects your spine on every lift.",
            cue = "Press opposite hand and knee lightly while extending the other side long.",
            difficulty = "Beginner"
        ),
        ExerciseSuggestion(
            name = "Bear Crawl Shoulder Taps",
            focusArea = FocusArea.FULL_BODY,
            equipment = "Bodyweight",
            setsReps = "3 × 40s",
            whyTryIt = "Total-body athletic burner lighting up shoulders, quads, and anti-rotation core.",
            cue = "Hover knees 1 inch off the floor and tap shoulders without swaying hips.",
            difficulty = "Beginner"
        ),
        ExerciseSuggestion(
            name = "Skater Bounds (Plyometric)",
            focusArea = FocusArea.CARDIO_HIIT,
            equipment = "Bodyweight",
            setsReps = "4 × 30s on / 30s rest",
            whyTryIt = "Athletic lateral power & cardio finisher that beats boring treadmill jogging.",
            cue = "Land softly on the outside leg, pause 1 beat, then bound sideways.",
            difficulty = "Intermediate"
        ),
        ExerciseSuggestion(
            name = "90/90 Hip Switches",
            focusArea = FocusArea.MOBILITY,
            equipment = "Mat / Floor",
            setsReps = "2 × 12 slow reps",
            whyTryIt = "Immediately opens stiff hips for deeper squats and faster leg recovery.",
            cue = "Stay tall through your chest and smoothly roll knees side to side.",
            difficulty = "Beginner"
        ),
    )
}
