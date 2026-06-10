package com.example.domain.model

data class Chapter(
    val id: String,
    val title: String,
    val classLevel: Int, // 11 or 12
    val unit: String,
    val learningObjectives: List<String>,
    val conceptSummary: String,
    val realLifeExample: String,
    val difficulty: String,
    val formulaSymbol: String,
    val formulaExplanation: String
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val isAssertionReason: Boolean = false
)

object ChapterData {
    val chapters = listOf(
        // Class 11 Chapters
        Chapter(
            id = "projectile_motion",
            title = "Motion in a Plane (Projectile Motion)",
            classLevel = 11,
            unit = "Kinematics",
            learningObjectives = listOf(
                "Understand the independent nature of horizontal and vertical velocities",
                "Formulate and analyze the trajectory of a projectile",
                "Calculate Max Height, Horizontal Range, and Time of Flight"
            ),
            conceptSummary = "A projectile is an object thrown with some initial velocity that moves along a curved path under the influence of gravity alone. Horizontal motion is constant-velocity (ax = 0), whereas vertical motion is constant-acceleration (ay = -g). This results in a parabolic trajectory.",
            realLifeExample = "A football kicked by a goalkeeper, an arrow shot from a bow, or a thrown basketball passing through the hoop.",
            difficulty = "Medium",
            formulaSymbol = "y = x\\tan\\theta - \\frac{gx^2}{2u^2\\cos^2\\theta}",
            formulaExplanation = "Equation of Trajectory, showing the horizontal coordinate x maps parabolically to height y based on initial velocity u and launch angle theta."
        ),
        Chapter(
            id = "shm",
            title = "Oscillations (Simple Harmonic Motion)",
            classLevel = 11,
            unit = "Waves and Oscillations",
            learningObjectives = listOf(
                "Define Simple Harmonic Motion as motion where restoring force is proportional to displacement",
                "Animate Spring-Mass system changes in real-time",
                "Identify energy exchange between kinetic and potential reservoirs"
            ),
            conceptSummary = "In Simple Harmonic Motion (SHM), the acceleration of the body is directly proportional to its displacement from the mean position and is always directed towards the mean position (F = -kx). Mechanical energy oscillates between pure Potential Energy (1/2 kx^2) and pure Kinetic Energy (1/2 mv^2).",
            realLifeExample = "A baby cradle swinging, a classic grandfather clock pendulum, or a shock absorber spring compressing on a vehicle.",
            difficulty = "Hard",
            formulaSymbol = "T = 2\\pi \\sqrt{\\frac{m}{k}}",
            formulaExplanation = "Time Period of Spring-Mass oscillator, showing how mass inertia increases duration, while stiffness k speeds up returns."
        ),
        // Class 12 Chapters
        Chapter(
            id = "coulombs_law",
            title = "Electric Charges and Fields (Coulomb's Law)",
            classLevel = 12,
            unit = "Electrostatics",
            learningObjectives = listOf(
                "State and visualize Coulomb's inverse square law",
                "Understand how forces act between like and unlike charges",
                "Analyze the electrostatic force vector in real-time"
            ),
            conceptSummary = "The magnitude of the electrostatic force between two point charges is directly proportional to the product of their charges and inversely proportional to the square of the distance between them. The force is attractive for opposite charges and repulsive for identical charges.",
            realLifeExample = "Static cling in winter clothing, rubbing a balloon on hair to pick up scraps of paper, or laser printing electrostatic toner adhesion.",
            difficulty = "Medium",
            formulaSymbol = "F = \\frac{1}{4\\pi\\varepsilon_0}\\frac{q_1 q_2}{r^2}",
            formulaExplanation = "Coulomb's Law equation, where r is the distance, and the constant ke is approximately 8.99 x 10^9 N m^2/C^2 scale electrostatic interaction."
        ),
        Chapter(
            id = "ray_optics",
            title = "Ray Optics (Refraction and Thin Lenses)",
            classLevel = 12,
            unit = "Optics",
            learningObjectives = listOf(
                "Analyze how focal lengths control real and virtual image rendering",
                "Track conjugate focus ray-tracing visually on the canvas",
                "Calculate lens maker configurations automatically"
            ),
            conceptSummary = "Thin lenses use curved surfaces to project light paths. Convex lenses act as converters (focusing parallel light rays to a real focus), while Concave lenses act as diverters (spreading light rays so they appear to originate from a virtual focus).",
            realLifeExample = "Reading glasses magnifying print, DSLR camera lenses, biological laboratory microscope magnifiers, or telescopes.",
            difficulty = "Hard",
            formulaSymbol = "\\frac{1}{f} = \\frac{1}{v} - \\frac{1}{u}",
            formulaExplanation = "Thin Lens Equation, relating the focal length f of the lens to the object distance u and image distance v."
        ),
        Chapter(
            id = "ohms_law",
            title = "Current Electricity (Ohm's Law Lab)",
            classLevel = 12,
            unit = "Current Electricity",
            learningObjectives = listOf(
                "Validate linear relationship between electric voltage V and current I",
                "Assemble circuit visualizers interactively inside the lab",
                "Observe errors and plot custom dynamic V-I graphs"
            ),
            conceptSummary = "Ohm's Law states that the electric current (I) flowing through a metallic conductor is directly proportional to the potential difference (V) across its ends, provided physical conditions (like temperature) remain constant: V = IR.",
            realLifeExample = "The dimmer switch dial on your living room lights, power supplies charging phones, or regulating flow to protect computer microprocessors.",
            difficulty = "Easy",
            formulaSymbol = "V = I \\times R",
            formulaExplanation = "Ohm's Law, demonstrating how potential difference drives current, moderated by resistance.",
            )
    )

    val quizzes = mapOf(
        "projectile_motion" to listOf(
            QuizQuestion(
                question = "At the highest point of projectile motion, what is the horizontal component of velocity?",
                options = listOf("g", "u * cos(θ)", "u * sin(θ)", "Zero"),
                correctIndex = 1,
                explanation = "The horizontal velocity component remains constant throughout the flight because there is no horizontal acceleration (neglecting air resistance). Hence, it is u * cos(θ)."
            ),
            QuizQuestion(
                question = "Assertion (A): For a given projectile velocity, maximum range is achieved when launched at 45 degrees.\nReason (R): The Range formula depends on sin(2θ), which maximizes at sin(90) = 1.",
                options = listOf(
                    "Both A and R are true and R is correct explanation of A",
                    "Both A and R are true but R is NOT correct explanation of A",
                    "A is true, R is false",
                    "A is false, R is true"
                ),
                correctIndex = 0,
                explanation = "Range R = (u² * sin(2θ)) / g. For R to be maximum, sin(2θ) must equal 1, which means 2θ = 90°, so θ = 45°. Both are true and R explains A perfectly."
            ),
            QuizQuestion(
                question = "A ball is thrown at 30 degrees with 20 m/s velocity. What is its Time of Flight? (Take g = 10 m/s²)",
                options = listOf("1.0 seconds", "2.0 seconds", "4.0 seconds", "0.5 seconds"),
                correctIndex = 1,
                explanation = "Time of Flight T = (2 * u * sin(θ)) / g. Here, T = (2 * 20 * sin(30°)) / 10 = (40 * 0.5) / 10 = 2 seconds."
            )
        ),
        "shm" to listOf(
            QuizQuestion(
                question = "In simple harmonic motion, where is the speed of the oscillating object maximum?",
                options = listOf("At positive extreme", "At negative extreme", "At the mean/equilibrium position", "It remains constant"),
                correctIndex = 2,
                explanation = "At the mean position, displacement x = 0, so potential energy is zero. All mechanical energy is kinetic, maximizing speed: v = ω * A."
            ),
            QuizQuestion(
                question = "Assertion (A): If the mass of the spring-mass system is quadrupled, the time period of oscillation doubles.\nReason (R): Time period is inversely proportional to mass.",
                options = listOf(
                    "Both A and R are true",
                    "A is true, R is false",
                    "A is false, R is true",
                    "Both A and R are false"
                ),
                correctIndex = 1,
                explanation = "T = 2π*√(m/k). Quadrupling mass increases T by √(4) = 2x, so (A) is true. However, (R) is false because time period is directly proportional to square root of mass, not inversely proportional."
            )
        ),
        "coulombs_law" to listOf(
            QuizQuestion(
                question = "How does the electrostatic force between two point charges change if the distance between them is doubled?",
                options = listOf("It doubles", "It keeps same", "It decreases to 1/4 of before", "It decreases to 1/2 of before"),
                correctIndex = 2,
                explanation = "Coulomb's Law follows an inverse-square relationship (F ∝ 1/r²). Doubling distance (r -> 2r) scales the force to 1/(2)² = 1/4 of its initial value."
            ),
            QuizQuestion(
                question = "What is the direction of the electric force exerted by a positive charge of +5uC on a negative charge of -3uC?",
                options = listOf("Repulsion (directed away)", "Attraction (directed towards the positive charge)", "Perpendicular to the joining line", "In circle around charge"),
                correctIndex = 1,
                explanation = "Opposite charges attract each other. Therefore, the force on the negative charge is directed towards the positive charge."
            )
        ),
        "ray_optics" to listOf(
            QuizQuestion(
                question = "A convex lens has a focal length of +10cm. If an object is placed 20cm away from the lens, where is the image formed?",
                options = listOf("Virtual image at 10cm", "Real image at 20cm on opposite side", "At infinity", "Real image at 10cm on opposite side"),
                correctIndex = 1,
                explanation = "Using 1/f = 1/v - 1/u (with sign convention, f=+10, u=-20). 1/10 = 1/v - 1/(-20) -> 1/v = 1/10 - 1/20 = 1/20. So v = +20cm. It's real and formed at twice the focus (2F) on the opposite side."
            ),
            QuizQuestion(
                question = "Which lens always forms a virtual, erect, and diminished image for all real objects?",
                options = listOf("Convex lens", "Concave lens", "Plano-convex lens", "Double convex lens"),
                correctIndex = 1,
                explanation = "A Concave lens always diverges rays and is therefore only able to build virtual, erect, and diminished images for real object boundaries."
            )
        ),
        "ohms_law" to listOf(
            QuizQuestion(
                question = "According to Ohm's Law, what does the slope of a Voltage vs Current graph (V on y-axis, I on x-axis) represent?",
                options = listOf("Conductance", "Resistance", "Electric Energy", "Power"),
                correctIndex = 1,
                explanation = "Since V = IR, when V is on the y-axis and I is on the x-axis, the slope (rise over run = ΔV/ΔI) equals the resistance R of the conductor."
            ),
            QuizQuestion(
                question = "Assertion (A): Ohmic conductors have a constant resistance even if we sweep voltages at constant temperature.\nReason (R): For ideal Ohmic resistors, current is strictly linear and directly proportional to the applied voltage.",
                options = listOf(
                    "Both A and R are true and R is correct explanation of A",
                    "Both A and R are true but R is NOT correct explanation of A",
                    "A is true, R is false",
                    "A is false, R is true"
                ),
                correctIndex = 0,
                explanation = "Ohmic materials maintain a linear V-I relationship under constant material properties. The linearity is the definition and proof of Constant Resistance."
            )
        )
    )
}
