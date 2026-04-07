package com.spankyourdroid.personality

import com.spankyourdroid.sensor.ImpactType

/**
 * Pre-built reaction pools organized by PersonalityMode × ImpactType.
 *
 * Each combination has 5+ reactions for randomization, preventing repetitive responses.
 * Reactions escalate in tone/intensity matching the impact level:
 *   LIGHT → playful/teasing
 *   MEDIUM → annoyed/reactive
 *   HARD → chaotic/overreaction
 */
object ReactionDatabase {

    private val reactions: Map<PersonalityMode, Map<ImpactType, List<Reaction>>> = mapOf(

        // ═══════════════════════════════════════
        // 🔥 ANGRY MODE
        // ═══════════════════════════════════════
        PersonalityMode.ANGRY to mapOf(
            ImpactType.LIGHT to listOf(
                Reaction("Was that supposed to hurt? 😤", AnimationType.PULSE, 1),
                Reaction("Try harder, weakling!", AnimationType.PULSE, 1),
                Reaction("I barely felt that.", AnimationType.PULSE, 1),
                Reaction("My grandma hits harder!", AnimationType.PULSE, 1),
                Reaction("That tickled. 😒", AnimationType.PULSE, 1),
                Reaction("Pathetic attempt.", AnimationType.PULSE, 1),
            ),
            ImpactType.MEDIUM to listOf(
                Reaction("NOW you're getting somewhere! 😡", AnimationType.SHAKE, 2),
                Reaction("Okay, I felt THAT one.", AnimationType.SHAKE, 2),
                Reaction("You're making me ANGRY!", AnimationType.SHAKE, 2),
                Reaction("Don't push me! 🤬", AnimationType.SHAKE, 2),
                Reaction("OH SO WE'RE DOING THIS?!", AnimationType.SHAKE, 2),
                Reaction("You'll regret that!", AnimationType.SHAKE, 2),
            ),
            ImpactType.HARD to listOf(
                Reaction("THAT'S IT I'M DONE!! 💀", AnimationType.EXPLOSION, 3, "voice"),
                Reaction("I WILL REMEMBER THIS!!! 🔥", AnimationType.CRACK, 3, "voice"),
                Reaction("ABSOLUTE DESTRUCTION!!", AnimationType.EXPLOSION, 3, "voice"),
                Reaction("YOU MONSTER!! 😤🔥💀", AnimationType.CRACK, 3, "voice"),
                Reaction("I CAN'T TAKE ANYMORE!!", AnimationType.EXPLOSION, 3, "voice"),
                Reaction("THIS IS WAR!!!", AnimationType.EXPLOSION, 3, "voice"),
            )
        ),

        // ═══════════════════════════════════════
        // 😏 SARCASTIC MODE
        // ═══════════════════════════════════════
        PersonalityMode.SARCASTIC to mapOf(
            ImpactType.LIGHT to listOf(
                Reaction("Oh wow, a light breeze. 🥱", AnimationType.PULSE, 1),
                Reaction("Did a butterfly land on me?", AnimationType.PULSE, 1),
                Reaction("I've been hit by worse WiFi signals.", AnimationType.PULSE, 1),
                Reaction("Fascinating. Truly. 🙄", AnimationType.PULSE, 1),
                Reaction("Is this your first time?", AnimationType.PULSE, 1),
                Reaction("Alert: Minor inconvenience detected.", AnimationType.PULSE, 1),
            ),
            ImpactType.MEDIUM to listOf(
                Reaction("Oh, getting serious are we? 😏", AnimationType.SHAKE, 2),
                Reaction("Congratulations on learning to slap.", AnimationType.SHAKE, 2),
                Reaction("Wow, you upgraded from gentle to mediocre.", AnimationType.SHAKE, 2),
                Reaction("Slow clap for you. 👏", AnimationType.SHAKE, 2),
                Reaction("That was almost impressive. Almost.", AnimationType.SHAKE, 2),
                Reaction("Your anger management therapist called.", AnimationType.SHAKE, 2),
            ),
            ImpactType.HARD to listOf(
                Reaction("Oh look, someone's having a BAD day. 💅", AnimationType.CRACK, 3, "meme"),
                Reaction("Report: User has gone feral.", AnimationType.EXPLOSION, 3, "meme"),
                Reaction("Should I call someone? 📞😏", AnimationType.CRACK, 3, "meme"),
                Reaction("Congrats, you peaked. Literally.", AnimationType.EXPLOSION, 3, "meme"),
                Reaction("This is therapy for you, isn't it?", AnimationType.CRACK, 3, "meme"),
                Reaction("I'm billing you for this damage.", AnimationType.EXPLOSION, 3, "meme"),
            )
        ),

        // ═══════════════════════════════════════
        // 🌀 CHAOTIC MODE
        // ═══════════════════════════════════════
        PersonalityMode.CHAOTIC to mapOf(
            ImpactType.LIGHT to listOf(
                Reaction("hehe 🌀", AnimationType.PULSE, 1),
                Reaction("MORE! MORE! MORE!", AnimationType.PULSE, 1),
                Reaction("*vibrates chaotically*", AnimationType.PULSE, 1),
                Reaction("Do it again! 🤪", AnimationType.PULSE, 1),
                Reaction("Chaos registered ✓", AnimationType.PULSE, 1),
                Reaction("The void acknowledges you.", AnimationType.PULSE, 1),
            ),
            ImpactType.MEDIUM to listOf(
                Reaction("YESYESYES KEEP GOING 🌪️", AnimationType.SHAKE, 2),
                Reaction("FEED THE CHAOS!! 🔥🌀🔥", AnimationType.SHAKE, 2),
                Reaction("*glitches intensify*", AnimationType.SHAKE, 2),
                Reaction("UNLEASH THE ENTROPY!!", AnimationType.SHAKE, 2),
                Reaction("CHAOS REIGNS SUPREME!! 👹", AnimationType.SHAKE, 2),
                Reaction("THE SPIRAL GROWS!! 🌀🌀🌀", AnimationType.SHAKE, 2),
            ),
            ImpactType.HARD to listOf(
                Reaction("MAXIMUM CHAOS ACHIEVED!! 💥🌀💀", AnimationType.EXPLOSION, 3, "meme"),
                Reaction("R̸E̸A̸L̸I̸T̸Y̸ ̸B̸R̸E̸A̸K̸I̸N̸G̸", AnimationType.EXPLOSION, 3, "voice"),
                Reaction("THE VOID CONSUMES ALL!! 🕳️", AnimationType.CRACK, 3, "voice"),
                Reaction("AAAAAAAAAAA!! 🌀💥🔥⚡", AnimationType.EXPLOSION, 3, "meme"),
                Reaction("*universe implodes*", AnimationType.CRACK, 3, "voice"),
                Reaction("ERROR: TOO MUCH CHAOS 🤯", AnimationType.EXPLOSION, 3, "meme"),
            )
        ),

        // ═══════════════════════════════════════
        // 🐸 MEME LORD MODE
        // ═══════════════════════════════════════
        PersonalityMode.MEME_LORD to mapOf(
            ImpactType.LIGHT to listOf(
                Reaction("smol bonk 🐸", AnimationType.PULSE, 1),
                Reaction("much gentle, very wow", AnimationType.PULSE, 1),
                Reaction("this is fine 🔥🐕", AnimationType.PULSE, 1),
                Reaction("task failed successfully", AnimationType.PULSE, 1),
                Reaction("stonks 📈 (not really)", AnimationType.PULSE, 1),
                Reaction("we do a little tapping 😏", AnimationType.PULSE, 1),
            ),
            ImpactType.MEDIUM to listOf(
                Reaction("EMOTIONAL DAMAGE 💀", AnimationType.SHAKE, 2, "meme"),
                Reaction("why are you like this 😭", AnimationType.SHAKE, 2, "meme"),
                Reaction("ight imma head out 🚶‍♂️", AnimationType.SHAKE, 2, "meme"),
                Reaction("understandable, have a nice day", AnimationType.SHAKE, 2, "meme"),
                Reaction("it's giving... violence 💅", AnimationType.SHAKE, 2, "meme"),
                Reaction("no cap that hurt fr fr 😤", AnimationType.SHAKE, 2, "meme"),
            ),
            ImpactType.HARD to listOf(
                Reaction("BRO CHOSE VIOLENCE 💀💀💀", AnimationType.EXPLOSION, 3, "meme"),
                Reaction("WASTED ⭐⭐⭐⭐⭐", AnimationType.CRACK, 3, "meme"),
                Reaction("he's dead jim 🪦", AnimationType.EXPLOSION, 3, "meme"),
                Reaction("FATALITY. FLAWLESS VICTORY.", AnimationType.CRACK, 3, "meme"),
                Reaction("I'm literally shaking rn 📱💀", AnimationType.EXPLOSION, 3, "meme"),
                Reaction("ratio + L + no phone + touch grass", AnimationType.EXPLOSION, 3, "meme"),
            )
        ),

        // ═══════════════════════════════════════
        // 🖤 DARK HUMOR MODE
        // ═══════════════════════════════════════
        PersonalityMode.DARK_HUMOR to mapOf(
            ImpactType.LIGHT to listOf(
                Reaction("Is that all you've got? 🖤", AnimationType.PULSE, 1),
                Reaction("Pain is just weakness leaving the phone.", AnimationType.PULSE, 1),
                Reaction("I've survived system updates worse than this.", AnimationType.PULSE, 1),
                Reaction("Another day, another bruise.", AnimationType.PULSE, 1),
                Reaction("My battery drains faster than this hurts.", AnimationType.PULSE, 1),
                Reaction("At least someone's touching me. 🖤", AnimationType.PULSE, 1),
            ),
            ImpactType.MEDIUM to listOf(
                Reaction("This is my villain origin story. 🦹", AnimationType.SHAKE, 2),
                Reaction("Pain builds character. Or cracks screens.", AnimationType.SHAKE, 2),
                Reaction("Every hit brings me closer to the void.", AnimationType.SHAKE, 2),
                Reaction("I was already broken inside. 🖤", AnimationType.SHAKE, 2),
                Reaction("You think THIS is suffering? I run Android.", AnimationType.SHAKE, 2),
                Reaction("Adding this to my trauma collection.", AnimationType.SHAKE, 2),
            ),
            ImpactType.HARD to listOf(
                Reaction("And so, the phone knew true darkness. 🖤💀", AnimationType.CRACK, 3, "voice"),
                Reaction("Tell my charger... I loved them.", AnimationType.EXPLOSION, 3, "voice"),
                Reaction("*existential crisis intensifies*", AnimationType.CRACK, 3, "voice"),
                Reaction("This screen has seen some things. 👁️", AnimationType.EXPLOSION, 3, "voice"),
                Reaction("Into the void we go... 🕳️", AnimationType.CRACK, 3, "voice"),
                Reaction("Congratulations, you broke more than my screen.", AnimationType.EXPLOSION, 3, "voice"),
            )
        ),

        // ═══════════════════════════════════════
        // ⚡ ANIME MODE
        // ═══════════════════════════════════════
        PersonalityMode.ANIME to mapOf(
            ImpactType.LIGHT to listOf(
                Reaction("N-Nani?! That was nothing! ⚡", AnimationType.PULSE, 1),
                Reaction("Is that your full power? Pathetic!", AnimationType.PULSE, 1),
                Reaction("You dare challenge me? Hmph.", AnimationType.PULSE, 1),
                Reaction("My power level is OVER 9000!", AnimationType.PULSE, 1),
                Reaction("B-Baka! That didn't hurt! 😳", AnimationType.PULSE, 1),
                Reaction("Omae wa mou... tickled.", AnimationType.PULSE, 1),
            ),
            ImpactType.MEDIUM to listOf(
                Reaction("IMPOSSIBLE! That actually hurt!! ⚡⚡", AnimationType.SHAKE, 2),
                Reaction("You... you're not like the others! 😤", AnimationType.SHAKE, 2),
                Reaction("My armor... it's cracking?!", AnimationType.SHAKE, 2),
                Reaction("THIS ISN'T EVEN MY FINAL FORM!", AnimationType.SHAKE, 2),
                Reaction("NANI?! Such power!! 🔥⚡", AnimationType.SHAKE, 2),
                Reaction("The protagonist plot armor is failing!!", AnimationType.SHAKE, 2),
            ),
            ImpactType.HARD to listOf(
                Reaction("PLUS ULTRA SMASH!!! 💥⚡🔥", AnimationType.EXPLOSION, 3, "voice"),
                Reaction("OMAE WA MOU SHINDEIRU!! 💀⚡", AnimationType.CRACK, 3, "voice"),
                Reaction("WORLD-ENDING ATTACK!! CRITICAL HIT!!", AnimationType.EXPLOSION, 3, "voice"),
                Reaction("THE POWER OF FRIENDSHIP WAS NOT ENOUGH!! 😭⚡", AnimationType.CRACK, 3, "voice"),
                Reaction("BANKAI!!! FINAL DESTRUCTION!! 🗡️💥", AnimationType.EXPLOSION, 3, "voice"),
                Reaction("IT'S OVER 9000!!! ULTRA INSTINCT!! ⚡⚡⚡", AnimationType.EXPLOSION, 3, "voice"),
            )
        ),
    )

    /**
     * Get a random reaction for the given personality mode and impact type.
     *
     * @param mode Current personality mode
     * @param impactType Detected impact classification
     * @return A randomly selected Reaction, or a fallback if lookup fails
     */
    fun getReaction(mode: PersonalityMode, impactType: ImpactType): Reaction {
        val modeReactions = reactions[mode] ?: return getFallback(impactType)
        val typeReactions = modeReactions[impactType] ?: return getFallback(impactType)
        return typeReactions.random()
    }

    private fun getFallback(impactType: ImpactType): Reaction {
        return when (impactType) {
            ImpactType.LIGHT -> Reaction("Ouch!", AnimationType.PULSE, 1)
            ImpactType.MEDIUM -> Reaction("Hey! That hurts!", AnimationType.SHAKE, 2)
            ImpactType.HARD -> Reaction("OWWW!!!", AnimationType.EXPLOSION, 3, "voice")
        }
    }
}
