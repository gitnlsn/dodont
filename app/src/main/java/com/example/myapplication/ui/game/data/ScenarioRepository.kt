package com.example.myapplication.ui.game.data

import com.example.myapplication.ui.game.models.Scenario
import com.example.myapplication.ui.game.models.Category
import com.example.myapplication.ui.game.models.Difficulty

class ScenarioRepository {
    
    private val allScenarios = listOf(
        // EVERYDAY scenarios
        Scenario(
            id = "everyday_001",
            description = "You find a $20 bill on the sidewalk with no one around",
            correctChoice = true,
            positiveOutcome = "Smart choice! Checking for lost property shows good character, and keeping unclaimed money found in public is generally legal.",
            negativeOutcome = "While honest, leaving money on the ground means someone less scrupulous will likely take it anyway!",
            category = Category.EVERYDAY,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        Scenario(
            id = "everyday_002",
            description = "Your neighbor's WiFi 'FreeWiFi123' has no password and your internet is down",
            correctChoice = false,
            positiveOutcome = "Good call! Using someone else's WiFi without permission could be considered theft of service.",
            negativeOutcome = "Oops! Even if it seems 'free', using someone's WiFi without asking is technically theft of service.",
            category = Category.EVERYDAY,
            difficulty = Difficulty.EASY,
            points = 10
        ),
        Scenario(
            id = "everyday_003",
            description = "You're running late and there's a parking spot in a '15 minute loading zone'",
            correctChoice = false,
            positiveOutcome = "Wise choice! Even when rushed, parking violations can lead to expensive tickets.",
            negativeOutcome = "Risky move! Those loading zones are heavily monitored and tickets can be costly.",
            category = Category.EVERYDAY,
            difficulty = Difficulty.EASY,
            points = 10
        ),
        Scenario(
            id = "everyday_004", 
            description = "The vending machine gave you extra change but there's a service number on it",
            correctChoice = true,
            positiveOutcome = "Excellent integrity! Companies appreciate honesty and sometimes reward it.",
            negativeOutcome = "While keeping a few cents seems harmless, it's technically theft and bad karma.",
            category = Category.EVERYDAY,
            difficulty = Difficulty.EASY,
            points = 10
        ),
        Scenario(
            id = "everyday_005",
            description = "You see a 'Wet Paint' sign but the paint looks dry",
            correctChoice = false,
            positiveOutcome = "Smart! Those signs stay up longer than needed to ensure complete drying. Better safe than sorry!",
            negativeOutcome = "Ouch! Paint can look dry on the surface but still be wet underneath. Now you need new clothes!",
            category = Category.EVERYDAY,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        
        // SOCIAL scenarios
        Scenario(
            id = "social_001",
            description = "Someone at the party is telling a story you know is exaggerated. Correct them publicly?",
            correctChoice = false,
            positiveOutcome = "Good social awareness! Calling someone out publicly usually embarrasses them and makes you look bad.",
            negativeOutcome = "Awkward! Now everyone's uncomfortable and you've made an enemy. Better to let small lies slide at parties.",
            category = Category.SOCIAL,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        Scenario(
            id = "social_002",
            description = "Your friend asks if their new haircut looks good, but it's genuinely terrible",
            correctChoice = false,
            positiveOutcome = "Diplomatic! 'It's very bold' or 'I like how confident you look' are much better than brutal honesty.",
            negativeOutcome = "Ooof! Your brutal honesty just shattered their confidence. Sometimes kindness trumps truth.",
            category = Category.SOCIAL,
            difficulty = Difficulty.HARD,
            points = 20
        ),
        Scenario(
            id = "social_003",
            description = "You're invited to a party but you'd rather stay home and watch Netflix",
            correctChoice = true,
            positiveOutcome = "Self-care wins! Forcing yourself to socialize when you need downtime often backfires.",
            negativeOutcome = "Sometimes pushing yourself to be social leads to unexpected fun and connections. You missed out!",
            category = Category.SOCIAL,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        Scenario(
            id = "social_004",
            description = "Your coworker keeps interrupting you during the meeting. Call them out?",
            correctChoice = false,
            positiveOutcome = "Professional move! Address this privately later to avoid workplace drama.",
            negativeOutcome = "Meeting derailed! Now it's about your conflict instead of the project. Handle this offline next time.",
            category = Category.SOCIAL,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        Scenario(
            id = "social_005",
            description = "You accidentally liked your ex's photo from 3 years ago while scrolling at 2am",
            correctChoice = false,
            positiveOutcome = "Smart! Unliking it quickly might go unnoticed. The late-night like is a classic mistake!",
            negativeOutcome = "Too late! They definitely got the notification. Now you look like you're stalking their old photos.",
            category = Category.SOCIAL,
            difficulty = Difficulty.EASY,
            points = 10
        ),
        
        // WORK scenarios
        Scenario(
            id = "work_001",
            description = "You finished your project early. Tell your boss right away?",
            correctChoice = false,
            positiveOutcome = "Strategic thinking! Use the extra time to polish your work or help colleagues. Quality over speed!",
            negativeOutcome = "Now you're the go-to person for rush jobs! Sometimes it's better to underpromise and overdeliver.",
            category = Category.WORK,
            difficulty = Difficulty.HARD,
            points = 20
        ),
        Scenario(
            id = "work_002",
            description = "You discover a serious bug in the system on Friday at 5pm",
            correctChoice = true,
            positiveOutcome = "Responsible choice! Critical bugs can cause major issues over the weekend. Your team will thank you.",
            negativeOutcome = "That bug could cause serious problems over the weekend! Sometimes work-life balance takes second priority.",
            category = Category.WORK,
            difficulty = Difficulty.HARD,
            points = 20
        ),
        Scenario(
            id = "work_003",
            description = "Your colleague takes credit for your idea in the meeting. Speak up immediately?",
            correctChoice = false,
            positiveOutcome = "Professional approach! Address this privately with them first, then your manager if needed.",
            negativeOutcome = "Confrontation in meetings makes everyone uncomfortable. Handle credit disputes privately first.",
            category = Category.WORK,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        Scenario(
            id = "work_004",
            description = "The client wants impossible changes with no extra budget or time",
            correctChoice = false,
            positiveOutcome = "Good boundary setting! Explaining constraints professionally protects the project and your sanity.",
            negativeOutcome = "Saying yes to impossible demands sets bad expectations and usually leads to project failure.",
            category = Category.WORK,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        Scenario(
            id = "work_005",
            description = "You notice your manager consistently arrives late and leaves early",
            correctChoice = false,
            positiveOutcome = "Wise restraint! Managers often have responsibilities and meetings you don't see. Mind your own schedule.",
            negativeOutcome = "This could backfire badly! Focus on your own performance rather than policing your boss.",
            category = Category.WORK,
            difficulty = Difficulty.HARD,
            points = 20
        ),
        
        // ABSURD scenarios
        Scenario(
            id = "absurd_001",
            description = "A pigeon steals your sandwich. Chase after it dramatically?",
            correctChoice = true,
            positiveOutcome = "Live your best life! That pigeon disrespected you and everyone saw it. Chase that bread thief!",
            negativeOutcome = "You let a pigeon punk you in public! Your sandwich is gone and your dignity took a hit too.",
            category = Category.ABSURD,
            difficulty = Difficulty.EASY,
            points = 10
        ),
        Scenario(
            id = "absurd_002",
            description = "You're alone in an elevator and the perfect opportunity to practice your Oscar acceptance speech arises",
            correctChoice = true,
            positiveOutcome = "Dreams require practice! You nailed that imaginary acceptance speech. Security camera footage will be legendary!",
            negativeOutcome = "Missed opportunity! When will you get another chance to practice accepting your Nobel Prize for Peace?",
            category = Category.ABSURD,
            difficulty = Difficulty.EASY,
            points = 10
        ),
        Scenario(
            id = "absurd_003",
            description = "You see someone struggling to parallel park. Offer to help?",
            correctChoice = true,
            positiveOutcome = "Good samaritan! You either helped someone learn or made a new friend. Win-win situation!",
            negativeOutcome = "That person spent 20 more minutes trying to park and probably dinged the other car. You could have helped!",
            category = Category.ABSURD,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        Scenario(
            id = "absurd_004",
            description = "The ice cream machine at McDonald's is actually working. Order a McFlurry?",
            correctChoice = true,
            positiveOutcome = "Historic moment! You witnessed a functioning McDonald's ice cream machine and got dessert. This is rarer than a unicorn!",
            negativeOutcome = "You passed up a once-in-a-lifetime opportunity! The machine probably broke 5 minutes later.",
            category = Category.ABSURD,
            difficulty = Difficulty.EASY,
            points = 10
        ),
        Scenario(
            id = "absurd_005",
            description = "You find a 'Do Not Press' button with no context whatsoever",
            correctChoice = false,
            positiveOutcome = "Self-control champion! That button probably controlled something important and you saved the day!",
            negativeOutcome = "Now you'll never know what it did! It could have dispensed free cookies or started the disco ball. Curiosity killed!",
            category = Category.ABSURD,
            difficulty = Difficulty.HARD,
            points = 20
        ),
        
        // EMERGENCY scenarios
        Scenario(
            id = "emergency_001",
            description = "You smell gas in your apartment building hallway",
            correctChoice = true,
            positiveOutcome = "Life-saving choice! Gas leaks are serious. You potentially prevented an explosion or carbon monoxide poisoning.",
            negativeOutcome = "Gas leaks can be deadly! Even if it turns out to be nothing, it's always better to be safe with potential gas hazards.",
            category = Category.EMERGENCY,
            difficulty = Difficulty.EASY,
            points = 25
        ),
        Scenario(
            id = "emergency_002",
            description = "Someone collapses in public and you know CPR but you're not certified",
            correctChoice = true,
            positiveOutcome = "Hero! Good Samaritan laws protect you, and any CPR is better than none. You potentially saved a life!",
            negativeOutcome = "Without immediate help, this person's chances decrease rapidly. Your uncertified CPR could still save their life!",
            category = Category.EMERGENCY,
            difficulty = Difficulty.MEDIUM,
            points = 25
        ),
        Scenario(
            id = "emergency_003",
            description = "Your friend is drunk and wants to drive home",
            correctChoice = false,
            positiveOutcome = "Potentially life-saving! Take their keys, call an Uber, or drive them yourself. True friends prevent disasters.",
            negativeOutcome = "You could have prevented a tragedy! Drunk driving kills. Real friends don't let friends drive drunk, even if they get mad.",
            category = Category.EMERGENCY,
            difficulty = Difficulty.EASY,
            points = 25
        ),
        Scenario(
            id = "emergency_004",
            description = "You see smoke coming from under a door in your building",
            correctChoice = true,
            positiveOutcome = "Perfect response! Don't open doors with smoke - call 911 immediately. You potentially saved lives and property.",
            negativeOutcome = "Fire spreads fast! Never investigate smoke alone. Call professionals immediately - they have the right equipment.",
            category = Category.EMERGENCY,
            difficulty = Difficulty.EASY,
            points = 25
        ),
        Scenario(
            id = "emergency_005",
            description = "Someone's phone is ringing from inside a locked car on a hot day",
            correctChoice = true,
            positiveOutcome = "Good instincts! Could be a child or pet in distress, or someone needing help. Call emergency services first!",
            negativeOutcome = "Could have been an emergency! Hot cars can be deadly. Always err on the side of caution in these situations.",
            category = Category.EMERGENCY,
            difficulty = Difficulty.MEDIUM,
            points = 25
        ),
        
        // Additional EVERYDAY scenarios
        Scenario(
            id = "everyday_006",
            description = "The cashier forgot to charge you for an expensive item at the bottom of your cart",
            correctChoice = true,
            positiveOutcome = "Great integrity! Honest customers are rare and appreciated. You'll sleep better tonight!",
            negativeOutcome = "The cashier might have to pay for the missing item from their paycheck. Honesty protects workers!",
            category = Category.EVERYDAY,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        Scenario(
            id = "everyday_007",
            description = "Your Uber driver is going the wrong way and traffic is getting worse",
            correctChoice = true,
            positiveOutcome = "Navigation saves time! Politely helping prevents a longer, more expensive ride for both of you.",
            negativeOutcome = "Now you're stuck in traffic going the wrong way, and your ride cost doubled. Speak up next time!",
            category = Category.EVERYDAY,
            difficulty = Difficulty.EASY,
            points = 10
        ),
        Scenario(
            id = "everyday_008",
            description = "You're at self-checkout and the machine says 'unexpected item in bagging area' but nothing's wrong",
            correctChoice = false,
            positiveOutcome = "Patient choice! These machines are sensitive. Wait for assistance rather than risk looking suspicious.",
            negativeOutcome = "Now security thinks you're trying to shoplift! Those machines are monitored closely for a reason.",
            category = Category.EVERYDAY,
            difficulty = Difficulty.EASY,
            points = 10
        ),
        
        // Additional SOCIAL scenarios  
        Scenario(
            id = "social_006",
            description = "Someone is loudly talking on their phone in a quiet library",
            correctChoice = true,
            positiveOutcome = "Polite intervention! Most people don't realize they're being disruptive and appreciate a gentle reminder.",
            negativeOutcome = "Everyone's trying to study but too polite to say anything. Sometimes someone needs to speak up!",
            category = Category.SOCIAL,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        Scenario(
            id = "social_007",
            description = "You're invited to a potluck but forgot to bring something. Show up empty-handed?",
            correctChoice = false,
            positiveOutcome = "Good save! Stopping for drinks, dessert, or flowers shows you care about contributing.",
            negativeOutcome = "Showing up empty-handed when everyone else brought food makes you look inconsiderate and freeloading.",
            category = Category.SOCIAL,
            difficulty = Difficulty.EASY,
            points = 10
        ),
        
        // Additional WORK scenarios
        Scenario(
            id = "work_006",
            description = "You overhear layoffs are coming but management hasn't announced it yet",
            correctChoice = false,
            positiveOutcome = "Professional discretion! Spreading rumors creates panic and could get you in trouble with management.",
            negativeOutcome = "Starting rumors creates chaos and makes you untrustworthy. Let official channels handle communications.",
            category = Category.WORK,
            difficulty = Difficulty.HARD,
            points = 20
        ),
        Scenario(
            id = "work_007",
            description = "Your computer crashes and you haven't saved your work in 2 hours",
            correctChoice = true,
            positiveOutcome = "Damage control! IT might be able to recover some work, and being proactive shows responsibility.",
            negativeOutcome = "Panicking and trying random fixes often makes data recovery harder. Call the experts immediately!",
            category = Category.WORK,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        
        // Additional ABSURD scenarios
        Scenario(
            id = "absurd_006",
            description = "You're home alone and hear a weird noise upstairs. Investigate like a horror movie character?",
            correctChoice = false,
            positiveOutcome = "Smart choice! Check doors/windows, grab your phone, and investigate cautiously or call someone first.",
            negativeOutcome = "This is literally how every horror movie starts! At least take a flashlight and your phone next time!",
            category = Category.ABSURD,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        Scenario(
            id = "absurd_007",
            description = "You find a perfectly good couch on the curb with a 'FREE' sign",
            correctChoice = false,
            positiveOutcome = "Wise restraint! Free furniture from strangers could have bedbugs, stains, or worse. Your current couch is fine!",
            negativeOutcome = "That couch looked too good to be true! It probably had bedbugs, mystery stains, or a haunted backstory.",
            category = Category.ABSURD,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        
        // More challenging scenarios
        Scenario(
            id = "mixed_001",
            description = "You witness a minor fender-bender and both drivers are arguing about whose fault it was",
            correctChoice = true,
            positiveOutcome = "Good citizenship! Your neutral witness account could help insurance companies determine fault fairly.",
            negativeOutcome = "Without witnesses, insurance might split fault 50/50 even if one person was clearly at fault. You could help justice!",
            category = Category.EVERYDAY,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        Scenario(
            id = "mixed_002",
            description = "Your date suggests splitting the check on what you thought was their treat",
            correctChoice = true,
            positiveOutcome = "Smooth recovery! Going with the flow shows flexibility and avoids awkwardness over money.",
            negativeOutcome = "Refusing to split makes you look cheap and entitled. Modern dating often involves sharing expenses!",
            category = Category.SOCIAL,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        Scenario(
            id = "mixed_003",
            description = "You're running late for an important meeting and there's a long line at the coffee shop",
            correctChoice = false,
            positiveOutcome = "Priorities! The meeting is more important than caffeine. You can grab coffee later.",
            negativeOutcome = "You're cranky and unfocused in the meeting without caffeine, and being late made a bad impression anyway!",
            category = Category.WORK,
            difficulty = Difficulty.EASY,
            points = 10
        ),
        Scenario(
            id = "mixed_004",
            description = "A street performer is really talented but you only have large bills in your wallet",
            correctChoice = true,
            positiveOutcome = "Generous spirit! Good art deserves support, and the performer will remember your kindness.",
            negativeOutcome = "You enjoyed the show but didn't support the artist. They're trying to make a living from their talent!",
            category = Category.SOCIAL,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        Scenario(
            id = "mixed_005",
            description = "Your GPS says to turn right but you can see the destination straight ahead",
            correctChoice = false,
            positiveOutcome = "Trust your eyes! GPS isn't perfect and sometimes takes inefficient routes or has outdated information.",
            negativeOutcome = "GPS usually knows about road closures, one-way streets, or other issues you can't see. Should have trusted the tech!",
            category = Category.EVERYDAY,
            difficulty = Difficulty.HARD,
            points = 20
        ),
        
        // Final scenarios to reach 50+
        Scenario(
            id = "final_001",
            description = "The person ahead of you in line is 50 cents short and holding up everyone",
            correctChoice = true,
            positiveOutcome = "Kind gesture! 50 cents is nothing to you but means everything to them. Good karma points earned!",
            negativeOutcome = "Everyone's annoyed at the delay, and the person feels embarrassed. Your small kindness could have helped!",
            category = Category.SOCIAL,
            difficulty = Difficulty.EASY,
            points = 10
        ),
        Scenario(
            id = "final_002",
            description = "You accidentally get two entrees delivered instead of one",
            correctChoice = true,
            positiveOutcome = "Honest choice! The restaurant will appreciate it and the driver won't get in trouble for the mistake.",
            negativeOutcome = "Free food is tempting but someone will get blamed for this mistake. Do the right thing!",
            category = Category.EVERYDAY,
            difficulty = Difficulty.MEDIUM,
            points = 15
        ),
        Scenario(
            id = "final_003",
            description = "Your friend posts an obviously fake news article on social media",
            correctChoice = true,
            positiveOutcome = "Fighting misinformation! Politely providing correct info helps combat fake news spread.",
            negativeOutcome = "Fake news spreads when good people say nothing. Your fact-check could prevent others from being misled!",
            category = Category.SOCIAL,
            difficulty = Difficulty.HARD,
            points = 20
        ),
        Scenario(
            id = "final_004",
            description = "You're in a crowded elevator and someone obviously didn't shower today",
            correctChoice = false,
            positiveOutcome = "Polite endurance! Everyone notices but saying something would embarrass them publicly.",
            negativeOutcome = "Now everyone's uncomfortable and that person is mortified. Some battles aren't worth fighting!",
            category = Category.SOCIAL,
            difficulty = Difficulty.EASY,
            points = 10
        ),
        Scenario(
            id = "final_005",
            description = "You see someone drop their wallet in a busy area",
            correctChoice = true,
            positiveOutcome = "Hero move! They'll be so grateful and you prevented them from losing money and having to replace cards.",
            negativeOutcome = "They probably didn't realize it was gone yet and would have lost everything! Always help with dropped wallets.",
            category = Category.EVERYDAY,
            difficulty = Difficulty.EASY,
            points = 10
        )
    )
    
    val usedScenarios = mutableSetOf<String>()
    
    fun getRandomScenario(): Scenario? {
        val availableScenarios = allScenarios.filter { it.id !in usedScenarios }
        if (availableScenarios.isEmpty()) {
            return null // No more scenarios available
        }
        
        val scenario = availableScenarios.random()
        usedScenarios.add(scenario.id)
        return scenario
    }
    
    fun getScenarioById(id: String): Scenario? {
        return allScenarios.find { it.id == id }
    }
    
    fun getScenariosByCategory(category: Category): List<Scenario> {
        return allScenarios.filter { it.category == category }
    }
    
    fun getScenariosByDifficulty(difficulty: Difficulty): List<Scenario> {
        return allScenarios.filter { it.difficulty == difficulty }
    }
    
    fun getTotalScenarios(): Int = allScenarios.size
    
    fun getRemainingScenarios(): Int = allScenarios.size - usedScenarios.size
    
    fun resetUsedScenarios() {
        usedScenarios.clear()
    }
    
    fun markScenarioAsUsed(scenarioId: String) {
        usedScenarios.add(scenarioId)
    }
}