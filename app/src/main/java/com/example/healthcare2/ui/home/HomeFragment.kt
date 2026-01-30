package com.example.healthcare2.ui.home

import android.net.Uri
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.healthcare2.HealthcareApp
import com.example.healthcare2.R
import com.example.healthcare2.databinding.FragmentHomeBinding
import com.example.healthcare2.model.Medication
import com.example.healthcare2.ui.MedicationAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var binding: FragmentHomeBinding
    private var timer: CountDownTimer? = null
    private val adapter = MedicationAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentHomeBinding.bind(view)

        binding.rvOtherMeds.layoutManager = LinearLayoutManager(context)
        binding.rvOtherMeds.adapter = adapter

        val app = requireActivity().application as HealthcareApp
        val user = app.userPreferences.getUser()

        binding.tvUserName.text = user?.name
        user?.image?.let {
            try {
                binding.ivProfile.setImageURI(Uri.parse(it))
            } catch (e: Exception) {
                // Ignore invalid uri
            }
        }

        lifecycleScope.launch {
            app.database.medicationDao().getAll().collectLatest { meds ->
                updateUI(meds, app.userPreferences.getTakenMeds())
            }
        }
        
        binding.btnMarkTaken.setOnClickListener {
             // We need to know WHICH med to mark. 
             // Ideally findNextMedication returns the ID too.
             // Re-calculate to simplify.
             val currentMeds = adapter.currentList // This usually holds 'other' meds, not the next one.
             // We need to fetch latest meds again or store them.
             // Let's grab the logic from updateUI, but this is messy. 
             // Better: Store 'currentNextMedId' in a variable.
        }
    }
    
    private var currentNextMedId: String? = null

    private fun updateUI(meds: List<Medication>, takenMeds: Set<String>) {
        if (meds.isEmpty()) {
            binding.cardNextMed.visibility = View.GONE
            binding.emptyState.visibility = View.VISIBLE
            binding.tvOtherMedsTitle.visibility = View.GONE
            binding.rvOtherMeds.visibility = View.GONE
            return
        }

        val nextMed = findNextMedication(meds, takenMeds)
        
        if (nextMed != null) {
            currentNextMedId = nextMed.med.id
            
            binding.cardNextMed.visibility = View.VISIBLE
            binding.emptyState.visibility = View.GONE
            
            binding.tvNextMedName.text = nextMed.med.name
            binding.tvNextMedDose.text = nextMed.med.dose
            binding.tvNextMedTime.text = nextMed.med.time
            binding.tvTomorrowBadge.isVisible = nextMed.dayOffset == 1
            
            // Reset state if not due yet logic? 
            // In React: if due -> Alarm Active. else -> Timer.
            
            // Simple timer start
            startTimer(nextMed.targetTime)
            
            // Bind Click Listener here to capture ID
             binding.btnMarkTaken.setOnClickListener {
                val app = requireActivity().application as HealthcareApp
                app.userPreferences.markMedTaken(nextMed.med.id)
                // Refresh happens automatically via flow if we emitted, but Prefs isn't a Flow.
                // We need to trigger a refresh. 
                // Since updateUI is called from Flow, and Prefs changed, 
                // Flow won't automatically re-emit unless DAO changed.
                // We need to manually re-call updateUI or make Prefs observable (SharedFlow).
                // Or just force re-render with new set.
                updateUI(meds, app.userPreferences.getTakenMeds())
            }
            
        } else {
             binding.cardNextMed.visibility = View.GONE
             binding.emptyState.visibility = View.VISIBLE
             currentNextMedId = null
        }
        
        // Populate Other Meds (All except next?)
        // Or all meds that are NOT the one in the card?
        val otherMeds = if (nextMed != null) {
            meds.filter { it.id != nextMed.med.id }
        } else {
            meds
        }
        
        if (otherMeds.isNotEmpty()) {
            binding.tvOtherMedsTitle.visibility = View.VISIBLE
            binding.rvOtherMeds.visibility = View.VISIBLE
            adapter.submitList(otherMeds)
        } else {
            binding.tvOtherMedsTitle.visibility = View.GONE
            binding.rvOtherMeds.visibility = View.GONE
        }
    }

    data class NextMed(val med: Medication, val targetTime: Long, val dayOffset: Int)

    private fun findNextMedication(meds: List<Medication>, takenMeds: Set<String>): NextMed? {
        val now = Calendar.getInstance()
        val currentDay = now.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sun. 
        
        var minDiff = Long.MAX_VALUE
        var candidate: NextMed? = null

        for (offset in 0..1) {
            val targetDate = Calendar.getInstance()
            targetDate.add(Calendar.DAY_OF_YEAR, offset)
            val dayOfWeek = targetDate.get(Calendar.DAY_OF_WEEK) - 1 

            for (med in meds) {
                // If it's today and already taken, skip.
                if (offset == 0 && takenMeds.contains(med.id)) continue
                
                if (med.days.contains(dayOfWeek)) {
                    val (h, m) = med.time.split(":").map { it.toInt() }
                    
                    val medTime = Calendar.getInstance()
                    medTime.timeInMillis = targetDate.timeInMillis
                    medTime.set(Calendar.HOUR_OF_DAY, h)
                    medTime.set(Calendar.MINUTE, m)
                    medTime.set(Calendar.SECOND, 0)

                    val diff = medTime.timeInMillis - now.timeInMillis
                    
                    // If offset is 0(today), diff must be > -threshold? 
                    // React logic: if (h < currentHours) -> passed.
                    // If we want "Next Due", we usually mean Future.
                    // But if it was due 5 mins ago and NOT taken, it should be the "Next" (Overdue).
                    
                    // Logic:
                    // If time is in future (diff > 0), it's a candidate.
                    // If time is in past (diff <= 0) AND offset=0 (today) AND NOT TAKEN -> it is OVERDUE candidate.
                    
                    // We want the EARLIEST one.
                    
                    if (offset == 0 && diff < 0) {
                        // Overdue! Priority!
                        // If we already have an overdue candidate, compare which is 'more' overdue?
                        // Or just take the first one?
                        // Let's treat overdue as priority.
                         return NextMed(med, medTime.timeInMillis, 0) // Return immediate
                    }
                    
                    if (diff > 0 && diff < minDiff) {
                        minDiff = diff
                        candidate = NextMed(med, medTime.timeInMillis, offset)
                    }
                }
            }
        }
        return candidate
    }

    private fun startTimer(targetTime: Long) {
        timer?.cancel()
        val diff = targetTime - System.currentTimeMillis()
        
        if (diff <= 0) {
            // ALARM STATE
            binding.tvTimer.text = "00:00:00"
            binding.cardNextMed.setCardBackgroundColor(requireContext().getColor(R.color.red_500))
            binding.tvAlarmActive.visibility = View.VISIBLE
            binding.layoutTimer.visibility = View.GONE
            binding.btnMarkTaken.visibility = View.VISIBLE
            binding.tvTomorrowBadge.visibility = View.GONE
            return
        }
        
        // NORMAL STATE
        binding.cardNextMed.setCardBackgroundColor(requireContext().getColor(R.color.blue_600))
        binding.tvAlarmActive.visibility = View.GONE
        binding.layoutTimer.visibility = View.VISIBLE
        binding.btnMarkTaken.visibility = View.GONE
        
        timer = object : CountDownTimer(diff, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val hours = millisUntilFinished / (1000 * 60 * 60)
                val minutes = (millisUntilFinished % (1000 * 60 * 60)) / (1000 * 60)
                val seconds = (millisUntilFinished % (1000 * 60)) / 1000
                binding.tvTimer.text = String.format("%02d:%02d:%02d", hours, minutes, seconds)
            }

            override fun onFinish() {
                binding.tvTimer.text = "00:00:00"
                binding.cardNextMed.setCardBackgroundColor(requireContext().getColor(R.color.red_500))
                binding.tvAlarmActive.visibility = View.VISIBLE
                binding.layoutTimer.visibility = View.GONE
                binding.btnMarkTaken.visibility = View.VISIBLE
            }
        }.start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        timer?.cancel()
    }
}
