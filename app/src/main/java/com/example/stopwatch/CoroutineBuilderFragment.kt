package com.example.stopwatch

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import kotlinx.coroutines.*

class CoroutineBuilderFragment : Fragment() {

    private lateinit var tvTime: TextView
    private lateinit var btnStartReset: Button
    private lateinit var btnReset: Button
    private lateinit var tvLapRecords: TextView
    private lateinit var tvMessage: TextView

    private var isRunning = false // 스톱워치 실행 상태
    private var elapsedTime = 0L // 스톱워치 경과 시간
    private var job: Job? = null // 코루틴 작업 관리
    private val lapRecords = mutableListOf<String>() // 랩타임 저장

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_coroutine_builder, container, false)

        tvTime = view.findViewById(R.id.tvTime)
        btnStartReset = view.findViewById(R.id.btnStartReset)
        btnReset = view.findViewById(R.id.btnReset)
        tvLapRecords = view.findViewById(R.id.tvLapRecords)
        tvMessage = view.findViewById(R.id.tvMessage)

        btnStartReset.setOnClickListener { toggleStopwatch() }
        btnReset.setOnClickListener { handleResetOrLap() }

        return view
    }

    private fun toggleStopwatch() {
        if (isRunning) {
            // 코루틴 중지
            job?.cancel()
            btnStartReset.text = "Start"
            btnReset.text = "Reset"
            tvMessage.visibility = View.GONE // 메시지 숨기기
        } else {
            // 코루틴 시작
            startStopwatch()
            btnStartReset.text = "Stop"
            btnReset.text = "Lap"
            tvMessage.visibility = View.VISIBLE // 메시지 보이기
            tvMessage.text = "코루틴 빌더로 동작 중..." // 메시지 표시
        }
        isRunning = !isRunning
    }

    // 메인 스레드에서 새로운 코루틴 시작
    private fun startStopwatch() {
        // CoroutineScope에서 새 코루틴 빌더 실행
        job = CoroutineScope(Dispatchers.Main).launch {
            while (true) {
                delay(10) // 10ms마다 경과 시간 증가
                elapsedTime += 10
                updateDisplay()
            }
        }
    }

    // 리셋 또는 랩 처리
    private fun handleResetOrLap() {
        if (isRunning) {
            // 실행 중일 때 랩 타임 기록
            recordLapTime()
        } else {
            // 정지 중일 때 스톱워치 리셋
            resetStopwatch()
        }
    }

    private fun recordLapTime() {
        val lapTime = formatTime(elapsedTime)
        lapRecords.add(lapTime)
        updateLapRecords()
    }

    private fun resetStopwatch() {
        elapsedTime = 0L
        isRunning = false
        job?.cancel() // 현재 코루틴 종료
        btnStartReset.text = "Start"
        btnReset.text = "Reset"
        lapRecords.clear() // 랩 타임 초기화
        updateDisplay()
        updateLapRecords()
    }

    private fun updateDisplay() {
        tvTime.text = formatTime(elapsedTime)
    }

    // 밀리초를 분, 초, 밀리초 형식으로 변환하여 문자열로 반환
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
