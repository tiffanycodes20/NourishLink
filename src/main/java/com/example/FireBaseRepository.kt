
package com.example.nourishlink

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseRepository {

    val auth: FirebaseAuth = FirebaseAuth.getInstance()
    val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    // REGISTER
    fun register(
        name: String,
        email: String,
        password: String,
        role: String,
        onResult: (Boolean, String) -> Unit
    ) {
        if (role !in listOf("donor", "recipient")) {
            onResult(false, "Invalid account role.")
            return
        }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid

                if (uid == null) {
                    onResult(false, "Account created but user ID was unavailable.")
                    return@addOnSuccessListener
                }

                val userData = hashMapOf(
                    "uid" to uid,
                    "name" to name,
                    "email" to email,
                    "role" to role,
                    "createdAt" to Timestamp.now()
                )

                db.collection("users").document(uid).set(userData)
                    .addOnSuccessListener {
                        onResult(true, "Account created.")
                    }
                    .addOnFailureListener {
                        onResult(
                            false,
                            it.localizedMessage ?: "Could not save profile."
                        )
                    }
            }
            .addOnFailureListener {
                onResult(
                    false,
                    it.localizedMessage ?: "Registration failed."
                )
            }
    }

    // LOGIN
    fun login(
        email: String,
        password: String,
        onResult: (Boolean, String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                onResult(true, "Welcome back.")
            }
            .addOnFailureListener {
                onResult(
                    false,
                    it.localizedMessage ?: "Login failed."
                )
            }
    }

    // LOAD FOOD BANKS
    fun loadFoodBanks(
        onResult: (List<FoodBankItem>, String?) -> Unit
    ) {
        db.collection("foodBanks")
            .orderBy("name")
            .get()
            .addOnSuccessListener { snapshot ->

                val banks = snapshot.documents.map { doc ->
                    FoodBankItem(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        type = doc.getString("type") ?: "Food Bank",
                        country = doc.getString("country") ?: "",
                        address = doc.getString("address") ?: "",
                        phone = doc.getString("phone") ?: "",
                        urgentNeeds = (doc.get("urgentNeeds") as? List<*>)
                            ?.filterIsInstance<String>() ?: emptyList(),
                        verified = doc.getBoolean("verified") ?: false
                    )
                }

                onResult(banks, null)
            }
            .addOnFailureListener {
                onResult(
                    emptyList(),
                    it.localizedMessage ?: "Could not load food banks."
                )
            }
    }

    // LOAD ONLY THE SIGNED-IN USER'S DONATIONS
    fun loadDonations(
        onResult: (List<DonationItem>, String?) -> Unit
    ) {
        val user = auth.currentUser

        if (user == null) {
            onResult(emptyList(), "Please sign in to view your donations.")
            return
        }

        db.collection("donations")
            .whereEqualTo("donorId", user.uid)
            .get()
            .addOnSuccessListener { snapshot ->

                val donations = snapshot.documents
                    .sortedByDescending {
                        it.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                    }
                    .map { doc ->
                        DonationItem(
                            id = doc.id,
                            title = doc.getString("title") ?: "",
                            donorId = doc.getString("donorId") ?: "",
                            donorName = doc.getString("donorName") ?: "",
                            destinationId = doc.getString("destinationId") ?: "",
                            destinationName = doc.getString("destinationName") ?: "",
                            quantity = doc.getString("quantity") ?: "",
                            description = doc.getString("description") ?: "",
                            status = doc.getString("status") ?: "Pledged"
                        )
                    }

                onResult(donations, null)
            }
            .addOnFailureListener {
                onResult(
                    emptyList(),
                    it.localizedMessage ?: "Could not load your donations."
                )
            }
    }

    // CREATE DONATION
    fun createDonation(
        title: String,
        quantity: String,
        description: String,
        bank: FoodBankItem,
        onResult: (Boolean, String) -> Unit
    ) {
        val user = auth.currentUser

        if (user == null) {
            onResult(false, "Sign in to submit a donation.")
            return
        }

        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { profile ->

                if (profile.getString("role") != "donor") {
                    onResult(false, "Only donor accounts can submit donations.")
                    return@addOnSuccessListener
                }

                val donorName =
                    profile.getString("name") ?: user.email ?: "Donor"

                val now = Timestamp.now()

                val donation = hashMapOf(
                    "title" to title,
                    "donorId" to user.uid,
                    "donorName" to donorName,
                    "destinationId" to bank.id,
                    "destinationName" to bank.name,
                    "quantity" to quantity,
                    "description" to description,
                    "status" to "Pledged",
                    "createdAt" to now,
                    "updatedAt" to now
                )

                db.collection("donations").add(donation)
                    .addOnSuccessListener { ref ->

                        val history = hashMapOf(
                            "donationId" to ref.id,
                            "donorId" to user.uid,
                            "status" to "Pledged",
                            "changedBy" to user.uid,
                            "changedAt" to Timestamp.now()
                        )

                        db.collection("donationHistory").add(history)
                            .addOnSuccessListener {
                                onResult(true, "Donation pledged successfully.")
                            }
                            .addOnFailureListener {
                                onResult(
                                    false,
                                    "Donation was saved, but its history could not be recorded."
                                )
                            }
                    }
                    .addOnFailureListener {
                        onResult(
                            false,
                            it.localizedMessage ?: "Could not submit donation."
                        )
                    }
            }
            .addOnFailureListener {
                onResult(
                    false,
                    it.localizedMessage ?: "Could not read your profile."
                )
            }
    }

    // ADVANCE ONLY THE OWNER'S DONATION
    fun advanceDonation(
        donation: DonationItem,
        onResult: (Boolean, String) -> Unit
    ) {
        val user = auth.currentUser

        if (user == null) {
            onResult(false, "Sign in to update donation status.")
            return
        }

        if (donation.donorId != user.uid) {
            onResult(false, "You cannot update another user's donation.")
            return
        }

        val next = when (donation.status) {
            "Pledged" -> "Scheduled"
            "Scheduled" -> "In Transit"
            "In Transit" -> "Delivered"
            else -> {
                onResult(false, "This donation is already delivered.")
                return
            }
        }

        val ref = db.collection("donations").document(donation.id)

        db.runTransaction { transaction ->
            val current = transaction.get(ref)

            if (current.getString("donorId") != user.uid) {
                throw IllegalStateException("You do not own this donation.")
            }

            if (current.getString("status") != donation.status) {
                throw IllegalStateException("Donation status has changed. Refresh and try again.")
            }

            transaction.update(
                ref,
                mapOf(
                    "status" to next,
                    "updatedAt" to Timestamp.now()
                )
            )

            null
        }.addOnSuccessListener {

            val history = hashMapOf(
                "donationId" to donation.id,
                "donorId" to user.uid,
                "status" to next,
                "changedBy" to user.uid,
                "changedAt" to Timestamp.now()
            )

            db.collection("donationHistory").add(history)
                .addOnSuccessListener {
                    onResult(true, "Donation status updated to $next.")
                }
                .addOnFailureListener {
                    onResult(
                        false,
                        "Status updated, but history could not be recorded."
                    )
                }

        }.addOnFailureListener {
            onResult(
                false,
                it.localizedMessage ?: "Could not update donation status."
            )
        }
    }

    // LOAD THE SIGNED-IN USER'S IMPACT TOTALS
    fun loadImpact(
        onResult: (Int, Int, String?) -> Unit
    ) {
        val user = auth.currentUser

        if (user == null) {
            onResult(0, 0, "Please sign in to view your impact.")
            return
        }

        db.collection("donations")
            .whereEqualTo("donorId", user.uid)
            .whereEqualTo("status", "Delivered")
            .get()
            .addOnSuccessListener { snapshot ->

                val delivered = snapshot.size()

                onResult(delivered, delivered, null)
            }
            .addOnFailureListener {
                onResult(
                    0,
                    0,
                    it.localizedMessage ?: "Could not load impact."
                )
            }
    }
}
