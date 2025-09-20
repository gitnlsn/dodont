package com.example.myapplication.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.myapplication.data.dao.ScenarioDao
import com.example.myapplication.data.dao.ScoreDao
import com.example.myapplication.data.entities.ScenarioEntity
import com.example.myapplication.data.entities.ScoreEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [ScenarioEntity::class, ScoreEntity::class],
    version = 1,
    exportSchema = false
)
abstract class GameDatabase : RoomDatabase() {

    abstract fun scenarioDao(): ScenarioDao
    abstract fun scoreDao(): ScoreDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getDatabase(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "game_database"
                )
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database.scenarioDao())
                    }
                }
            }

            suspend fun populateDatabase(scenarioDao: ScenarioDao) {
                // Clear all scenarios first
                scenarioDao.deleteAllScenarios()

                // Add initial scenarios
                val scenarios = getInitialScenarios()
                scenarioDao.insertScenarios(scenarios)
            }

            private fun getInitialScenarios(): List<ScenarioEntity> {
                return listOf(
                    // EVERYDAY scenarios
                    ScenarioEntity(
                        description = "You find a $20 bill on the sidewalk with no one around",
                        correctChoice = true,
                        positiveOutcome = "Smart choice! Checking for lost property shows good character, and keeping unclaimed money found in public is generally legal.",
                        negativeOutcome = "While honest, leaving money on the ground means someone less scrupulous will likely take it anyway!",
                        category = "everyday",
                        points = 15
                    ),
                    ScenarioEntity(
                        description = "Your neighbor's WiFi 'FreeWiFi123' has no password and your internet is down",
                        correctChoice = false,
                        positiveOutcome = "Good call! Using someone else's WiFi without permission could be considered theft of service.",
                        negativeOutcome = "Oops! Even if it seems 'free', using someone's WiFi without asking is technically theft of service.",
                        category = "everyday",
                        points = 10
                    ),
                    ScenarioEntity(
                        description = "You're running late and there's a parking spot in a '15 minute loading zone'",
                        correctChoice = false,
                        positiveOutcome = "Wise choice! Even when rushed, parking violations can lead to expensive tickets.",
                        negativeOutcome = "Risky move! Those loading zones are heavily monitored and tickets can be costly.",
                        category = "everyday",
                        points = 10
                    ),
                    ScenarioEntity(
                        description = "The vending machine gave you extra change but there's a service number on it",
                        correctChoice = true,
                        positiveOutcome = "Excellent integrity! Companies appreciate honesty and sometimes reward it.",
                        negativeOutcome = "While keeping a few cents seems harmless, it's technically theft and bad karma.",
                        category = "everyday",
                        points = 10
                    ),
                    ScenarioEntity(
                        description = "You see someone drop a $5 bill getting into their car",
                        correctChoice = true,
                        positiveOutcome = "Great choice! Returning lost money builds trust and community goodwill.",
                        negativeOutcome = "You missed a chance to help someone and do the right thing.",
                        category = "everyday",
                        points = 10
                    ),
                    ScenarioEntity(
                        description = "The grocery store cashier forgot to charge you for one item",
                        correctChoice = true,
                        positiveOutcome = "Honest move! Pointing out the mistake shows integrity and helps the cashier.",
                        negativeOutcome = "That's technically shoplifting, even if unintentional!",
                        category = "everyday",
                        points = 10
                    ),
                    ScenarioEntity(
                        description = "Your apartment lease says 'no pets' but you want to get a hamster",
                        correctChoice = false,
                        positiveOutcome = "Smart! Violating lease terms could result in eviction or fines.",
                        negativeOutcome = "Bad move! Even small pets violate lease terms and could cost you your deposit.",
                        category = "everyday",
                        points = 10
                    ),
                    ScenarioEntity(
                        description = "You accidentally scraped someone's car in the parking lot - no witnesses",
                        correctChoice = true,
                        positiveOutcome = "Excellent! Leaving a note is both legally and morally the right thing to do.",
                        negativeOutcome = "Hit and run is illegal! You could face serious charges if caught.",
                        category = "everyday",
                        points = 15
                    ),
                    ScenarioEntity(
                        description = "Your friend asks you to lie and say they were with you last night",
                        correctChoice = false,
                        positiveOutcome = "Good call! Being an alibi for unknown activities could make you an accessory.",
                        negativeOutcome = "Dangerous! You could become an accessory to a crime without knowing it.",
                        category = "everyday",
                        points = 15
                    ),
                    ScenarioEntity(
                        description = "You find a phone on the bus seat",
                        correctChoice = true,
                        positiveOutcome = "Great choice! Turning it in or contacting the owner helps someone recover their device.",
                        negativeOutcome = "That's theft! Keeping lost property is illegal in most places.",
                        category = "everyday",
                        points = 10
                    ),

                    // WORK scenarios
                    ScenarioEntity(
                        description = "Your coworker asks you to clock them in while they're running late",
                        correctChoice = false,
                        positiveOutcome = "Smart decision! Time card fraud can get you both fired.",
                        negativeOutcome = "Risky! That's time card fraud and grounds for immediate termination.",
                        category = "work",
                        points = 15
                    ),
                    ScenarioEntity(
                        description = "You notice a significant error in your favor on your paycheck",
                        correctChoice = true,
                        positiveOutcome = "Honest choice! Companies will eventually catch payroll errors and you'll have to pay it back.",
                        negativeOutcome = "They'll find this eventually and you'll owe it back, possibly with penalties.",
                        category = "work",
                        points = 10
                    ),
                    ScenarioEntity(
                        description = "Your boss asks you to 'massage' the quarterly numbers",
                        correctChoice = false,
                        positiveOutcome = "Excellent judgment! Financial fraud is a serious crime with major consequences.",
                        negativeOutcome = "Terrible idea! That's fraud and could lead to criminal charges.",
                        category = "work",
                        points = 20
                    ),
                    ScenarioEntity(
                        description = "You can take office supplies home since 'everyone does it'",
                        correctChoice = false,
                        positiveOutcome = "Good ethics! Even small thefts can lead to termination.",
                        negativeOutcome = "That's still theft! Many people have been fired for taking office supplies.",
                        category = "work",
                        points = 10
                    ),
                    ScenarioEntity(
                        description = "Your colleague shares confidential salary information with you",
                        correctChoice = false,
                        positiveOutcome = "Wise choice! Spreading confidential information can violate company policy.",
                        negativeOutcome = "Dangerous! Discussing confidential information could get you in trouble.",
                        category = "work",
                        points = 10
                    ),

                    // SOCIAL scenarios
                    ScenarioEntity(
                        description = "Your friend asks to use your ID to buy alcohol - they're 20",
                        correctChoice = false,
                        positiveOutcome = "Smart! Lending ID for alcohol purchase is illegal and risks your license.",
                        negativeOutcome = "Illegal! You could lose your license and face criminal charges.",
                        category = "social",
                        points = 15
                    ),
                    ScenarioEntity(
                        description = "Someone at a party offers you drugs 'just this once'",
                        correctChoice = false,
                        positiveOutcome = "Excellent decision! Avoiding illegal substances keeps you safe and legal.",
                        negativeOutcome = "Dangerous choice! Drug possession has serious legal consequences.",
                        category = "social",
                        points = 20
                    ),
                    ScenarioEntity(
                        description = "Your date is drunk and insists they're 'fine to drive'",
                        correctChoice = false,
                        positiveOutcome = "Great call! Never let someone drive drunk - call them a ride instead.",
                        negativeOutcome = "Terrible decision! You could be liable if they hurt someone.",
                        category = "social",
                        points = 20
                    ),
                    ScenarioEntity(
                        description = "Friends want to sneak into a movie theater without paying",
                        correctChoice = false,
                        positiveOutcome = "Good choice! Theater hopping is theft of service.",
                        negativeOutcome = "That's theft! You could be banned or charged with trespassing.",
                        category = "social",
                        points = 10
                    ),
                    ScenarioEntity(
                        description = "Your group wants to dine-and-dash from a restaurant",
                        correctChoice = false,
                        positiveOutcome = "Excellent judgment! That's theft and you made the right call.",
                        negativeOutcome = "That's theft! You could face criminal charges and hurt the workers.",
                        category = "social",
                        points = 15
                    ),

                    // ONLINE scenarios
                    ScenarioEntity(
                        description = "You receive a text: 'Your package is delayed. Click here to reschedule'",
                        correctChoice = false,
                        positiveOutcome = "Smart! That's likely a phishing scam. Check directly with the carrier.",
                        negativeOutcome = "Dangerous! That's probably a phishing scam to steal your information.",
                        category = "online",
                        points = 15
                    ),
                    ScenarioEntity(
                        description = "A streaming site offers free movies 'no registration required'",
                        correctChoice = false,
                        positiveOutcome = "Good call! Piracy sites often contain malware and are illegal.",
                        negativeOutcome = "Risky! That's likely piracy and could infect your device with malware.",
                        category = "online",
                        points = 10
                    ),
                    ScenarioEntity(
                        description = "Someone online offers to double your cryptocurrency investment",
                        correctChoice = false,
                        positiveOutcome = "Wise choice! That's a classic scam - if it sounds too good to be true, it is.",
                        negativeOutcome = "That's a scam! You'll lose everything you send them.",
                        category = "online",
                        points = 15
                    ),
                    ScenarioEntity(
                        description = "You get an email: 'IRS Notice - You owe back taxes, pay immediately'",
                        correctChoice = false,
                        positiveOutcome = "Smart! The IRS doesn't email about taxes - that's a scam.",
                        negativeOutcome = "Scam alert! The IRS only contacts by mail, never by email.",
                        category = "online",
                        points = 15
                    ),
                    ScenarioEntity(
                        description = "A popup says 'Your computer is infected! Call this number now!'",
                        correctChoice = false,
                        positiveOutcome = "Good instincts! That's a tech support scam.",
                        negativeOutcome = "That's a scam! They'll charge you for fake services or steal your info.",
                        category = "online",
                        points = 10
                    ),

                    // LEGAL scenarios
                    ScenarioEntity(
                        description = "You're asked to be a witness but 'didn't really see what happened'",
                        correctChoice = false,
                        positiveOutcome = "Good choice! False testimony is perjury, a serious crime.",
                        negativeOutcome = "That's perjury! Lying under oath is a felony.",
                        category = "legal",
                        points = 20
                    ),
                    ScenarioEntity(
                        description = "Your taxes are due but you can 'fudge' some deductions",
                        correctChoice = false,
                        positiveOutcome = "Smart! Tax fraud has severe penalties including jail time.",
                        negativeOutcome = "Terrible idea! Tax fraud can lead to huge fines and imprisonment.",
                        category = "legal",
                        points = 20
                    ),
                    ScenarioEntity(
                        description = "You're offered cash for work 'under the table' to avoid taxes",
                        correctChoice = false,
                        positiveOutcome = "Good decision! Unreported income is tax evasion.",
                        negativeOutcome = "That's tax evasion! Both you and the employer could face penalties.",
                        category = "legal",
                        points = 15
                    ),
                    ScenarioEntity(
                        description = "Someone offers to sell you a 'killer deal' on electronics from their trunk",
                        correctChoice = false,
                        positiveOutcome = "Smart! Those are likely stolen goods and buying them is illegal.",
                        negativeOutcome = "Those are probably stolen! Buying stolen goods is a crime.",
                        category = "legal",
                        points = 15
                    ),
                    ScenarioEntity(
                        description = "You can claim your roommate's child as a dependent for tax benefits",
                        correctChoice = false,
                        positiveOutcome = "Wise choice! Falsely claiming dependents is tax fraud.",
                        negativeOutcome = "That's tax fraud! You could face serious penalties and audits.",
                        category = "legal",
                        points = 15
                    ),

                    // ETHICAL scenarios
                    ScenarioEntity(
                        description = "You overhear insider information about a stock at a party",
                        correctChoice = false,
                        positiveOutcome = "Excellent judgment! Insider trading is a federal crime.",
                        negativeOutcome = "That's insider trading! You could face SEC charges and prison time.",
                        category = "ethical",
                        points = 20
                    ),
                    ScenarioEntity(
                        description = "Your friend's ex asks you to share their new phone number",
                        correctChoice = false,
                        positiveOutcome = "Good call! Respecting privacy protects your friend's safety.",
                        negativeOutcome = "Bad move! You violated your friend's privacy and potentially their safety.",
                        category = "ethical",
                        points = 10
                    ),
                    ScenarioEntity(
                        description = "You find your coworker's salary info left on the printer",
                        correctChoice = false,
                        positiveOutcome = "Professional choice! Looking at confidential info violates workplace ethics.",
                        negativeOutcome = "Unethical! Reading confidential information violates trust and policy.",
                        category = "ethical",
                        points = 10
                    ),
                    ScenarioEntity(
                        description = "The ATM dispensed an extra $100 bill",
                        correctChoice = true,
                        positiveOutcome = "Honest choice! Banks track every penny and will catch the error.",
                        negativeOutcome = "The bank will find this error and deduct it from your account later.",
                        category = "ethical",
                        points = 15
                    ),
                    ScenarioEntity(
                        description = "You can use your student email for a discount after graduating",
                        correctChoice = false,
                        positiveOutcome = "Good ethics! Using expired student status is fraud.",
                        negativeOutcome = "That's fraud! Misrepresenting your status for discounts is illegal.",
                        category = "ethical",
                        points = 10
                    )
                )
            }
        }
    }
}