package com.example.spliteasy.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.spliteasy.data.local.dao.BillDao
import com.example.spliteasy.data.local.dao.GroupDao
import com.example.spliteasy.data.local.dao.MemberDao
import com.example.spliteasy.data.local.dao.SettlementDao
import com.example.spliteasy.data.local.entity.BillEntity
import com.example.spliteasy.data.local.entity.BillParticipantEntity
import com.example.spliteasy.data.local.entity.GroupEntity
import com.example.spliteasy.data.local.entity.MemberEntity
import com.example.spliteasy.data.local.entity.SettlementEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        GroupEntity::class,
        MemberEntity::class,
        BillEntity::class,
        BillParticipantEntity::class,
        SettlementEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun groupDao(): GroupDao
    abstract fun memberDao(): MemberDao
    abstract fun billDao(): BillDao
    abstract fun settlementDao(): SettlementDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "spliteasy_database"
                )
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration()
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
                        populateInitialData(database)
                    }
                }
            }
        }

        private suspend fun populateInitialData(db: AppDatabase) {
            // Group 1: Goa Beach Trip 🏖️
            val goaGroupId = db.groupDao().insertGroup(
                GroupEntity(
                    name = "Goa Trip 🏖️",
                    description = "Weekend getaway with college buddies",
                    category = "Trip"
                )
            )

            val mRahul = db.memberDao().insertMember(
                MemberEntity(groupId = goaGroupId, name = "Rahul (You)", upiId = "rahul@upi", phoneNumber = "+919876543210")
            )
            val mPriya = db.memberDao().insertMember(
                MemberEntity(groupId = goaGroupId, name = "Priya", upiId = "priya@okicici", phoneNumber = "+919876543211")
            )
            val mAnkit = db.memberDao().insertMember(
                MemberEntity(groupId = goaGroupId, name = "Ankit", upiId = "ankit@paytm", phoneNumber = "+919876543212")
            )
            val mNeha = db.memberDao().insertMember(
                MemberEntity(groupId = goaGroupId, name = "Neha", upiId = "neha@ybl", phoneNumber = "+919876543213")
            )

            // Bill 1: Beach Villa Stay - ₹12,000 paid by Rahul (split equally among 4)
            db.billDao().insertBillWithParticipants(
                bill = BillEntity(
                    groupId = goaGroupId,
                    title = "Beach Villa Booking 🏨",
                    totalAmount = 12000.0,
                    paidByMemberId = mRahul,
                    splitType = "EQUAL",
                    category = "Accommodation"
                ),
                participants = listOf(
                    BillParticipantEntity(billId = 0, memberId = mRahul, owedAmount = 3000.0),
                    BillParticipantEntity(billId = 0, memberId = mPriya, owedAmount = 3000.0),
                    BillParticipantEntity(billId = 0, memberId = mAnkit, owedAmount = 3000.0),
                    BillParticipantEntity(billId = 0, memberId = mNeha, owedAmount = 3000.0)
                )
            )

            // Bill 2: Dinner & Drinks - ₹4,800 paid by Priya
            db.billDao().insertBillWithParticipants(
                bill = BillEntity(
                    groupId = goaGroupId,
                    title = "Seafood Dinner 🦐🍷",
                    totalAmount = 4800.0,
                    paidByMemberId = mPriya,
                    splitType = "EQUAL",
                    category = "Dining"
                ),
                participants = listOf(
                    BillParticipantEntity(billId = 0, memberId = mRahul, owedAmount = 1200.0),
                    BillParticipantEntity(billId = 0, memberId = mPriya, owedAmount = 1200.0),
                    BillParticipantEntity(billId = 0, memberId = mAnkit, owedAmount = 1200.0),
                    BillParticipantEntity(billId = 0, memberId = mNeha, owedAmount = 1200.0)
                )
            )

            // Bill 3: Water Sports - ₹6,000 paid by Ankit
            db.billDao().insertBillWithParticipants(
                bill = BillEntity(
                    groupId = goaGroupId,
                    title = "Water Sports & Scuba 🪂",
                    totalAmount = 6000.0,
                    paidByMemberId = mAnkit,
                    splitType = "EQUAL",
                    category = "Activities"
                ),
                participants = listOf(
                    BillParticipantEntity(billId = 0, memberId = mRahul, owedAmount = 1500.0),
                    BillParticipantEntity(billId = 0, memberId = mPriya, owedAmount = 1500.0),
                    BillParticipantEntity(billId = 0, memberId = mAnkit, owedAmount = 1500.0),
                    BillParticipantEntity(billId = 0, memberId = mNeha, owedAmount = 1500.0)
                )
            )

            // Group 2: Flatmates 🏠
            val flatGroupId = db.groupDao().insertGroup(
                GroupEntity(
                    name = "Flat 302 🏠",
                    description = "Monthly house expenses & rent",
                    category = "Home"
                )
            )
            val fSelf = db.memberDao().insertMember(
                MemberEntity(groupId = flatGroupId, name = "Rahul (You)", upiId = "rahul@upi")
            )
            val fAman = db.memberDao().insertMember(
                MemberEntity(groupId = flatGroupId, name = "Aman", upiId = "aman@gpay")
            )
            val fRohan = db.memberDao().insertMember(
                MemberEntity(groupId = flatGroupId, name = "Rohan", upiId = "rohan@sbi")
            )

            db.billDao().insertBillWithParticipants(
                bill = BillEntity(
                    groupId = flatGroupId,
                    title = "Wifi & Electricity Bill ⚡",
                    totalAmount = 3000.0,
                    paidByMemberId = fSelf,
                    splitType = "EQUAL",
                    category = "Utilities"
                ),
                participants = listOf(
                    BillParticipantEntity(billId = 0, memberId = fSelf, owedAmount = 1000.0),
                    BillParticipantEntity(billId = 0, memberId = fAman, owedAmount = 1000.0),
                    BillParticipantEntity(billId = 0, memberId = fRohan, owedAmount = 1000.0)
                )
            )
        }
    }
}
