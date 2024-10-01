package com.example.stopwatch

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import java.util.*
import kotlin.concurrent.timer

class StopWatchFragment : Fragment() {

    private lateinit var tvTime: TextView
    private lateinit var btnStartReset: Button
    private lateinit var btnReset: Button
    private lateinit var tvLapRecords: TextView

    private var isRunning = false
    private var elapsedTime = 0L
    private var timerTask: Timer? = null
    private val lapRecords = mutableListOf<String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_stopwatch, container, false)

        tvTime = view.findViewById(R.id.tvTime)
        btnStartReset = view.findViewById(R.id.btnStartReset)
        btnReset = view.findViewById(R.id.btnReset)
        tvLapRecords = view.findViewById(R.id.tvLapRecords)

        // Start/Stop 버튼 클릭 리스너
        btnStartReset.setOnClickListener { toggleStopwatch() }

        // Reset/Lap 버튼 클릭 리스너
        btnReset.setOnClickListener { handleResetOrLap() }

        return view
    }

    private fun toggleStopwatch() {
        if (isRunning) {
            // 타이머 중지
            stopTimer()
            btnStartReset.text = "Start"
            btnReset.text = "Reset"
        } else {
            // 타이머 시작
            startStopwatch()
            btnStartReset.text = "Stop"
            btnReset.text = "Lap"
        }
        isRunning = !isRunning
    }

    private fun startStopwatch() {
        timerTask = timer(period = 10) { // 10ms 간격으로 실행
            elapsedTime += 10
            // Main Thread에서 UI 업데이트
            requireActivity().runOnUiThread {
                updateDisplay()
            }
        }
    }

    private fun stopTimer() {
        timerTask?.cancel()
        timerTask = null
    }

    private fun handleResetOrLap() {
        if (isRunning) {
            // 구간 기록 추가
            recordLapTime()
        } else {
            // 스톱워치 리셋
            resetStopwatch()
        }
    }

    private fun recordLapTime() {
        val lapTime = formatTime(elapsedTime)
        lapRecords.add(lapTime)
        updateLapRecords()
    }

    private fun resetStopwatch() {
        stopTimer()
        elapsedTime = 0L
        isRunning = false
        btnStartReset.text = "Start"
        btnReset.text = "Reset"
        lapRecords.clear()
        updateDisplay()
        updateLapRecords()
    }

    private fun updateDisplay() {
        tvTime.text = formatTime(elapsedTime)
    }

    private fun formatTime(elapsedTime: Long): String {
        val minutes = (elapsedTime / 60000).toString().padStart(2, '0')
        val seconds = ((elapsedTime % 60000) / 1000).toString().padStart(2, '0')
        val milliseconds = ((elapsedTime % 1000) / 10).toString().padStart(2, '0')
        return "$minutes:$seconds:$milliseconds"
    }

    private fun updateLapRecords() {
        val lapRecordText = lapRecords.joinToString("\n")
        tvLapRecords.text = lapRecordText
    }
}
