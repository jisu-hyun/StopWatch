package com.example.stopwatch

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class FlowFragment : Fragment() {
    private lateinit var tvTime: TextView
    private lateinit var btnStartReset: Button
    private lateinit var btnLap: Button
    private lateinit var tvLapRecords: TextView
    private lateinit var tvFlowMessage: TextView // 추가된 메시지 TextView

    private var elapsedTime = 0L // 스톱워치 경과시간
    private var isRunning = false // 스톱워치 실행상태
    private var job: Job? = null // 코루틴 작업 관리
    private val lapRecords = mutableListOf<String>() // 랩타임 저장

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_flow, container, false)

        tvTime = view.findViewById(R.id.tvTime)
        btnStartReset = view.findViewById(R.id.btnStartReset)
        btnLap = view.findViewById(R.id.btnLap)
        tvLapRecords = view.findViewById(R.id.tvLapRecords)
        tvFlowMessage = view.findViewById(R.id.tvFlowMessage) // 메시지 TextView 초기화

        btnStartReset.setOnClickListener { toggleStopwatch() }
        btnLap.setOnClickListener { handleLapOrReset() }

        return view
    }

    private fun toggleStopwatch() {
        if (isRunning) { // 실행 중이면 중지
            isRunning = false
            job?.cancel()
            btnStartReset.text = "Start" // Start로 변경
            btnLap.text = "Reset"
            tvFlowMessage.visibility = View.GONE // 메시지 숨기기
        } else {  // 시작
            isRunning = true
            tvFlowMessage.visibility = View.VISIBLE // 메시지 보이기
            tvFlowMessage.text = "플로우로 동작 중" // 메시지 업데이트
            startStopwatch()
            btnStartReset.text = "Stop" // Stop으로 변경
            btnLap.text = "Lap" // Lap으로 유지
        }
    }

    // getTickerFlow() 메서드를 통해 10ms마다 경과 시간을 증가시키고 updateDisplay() 메서드를 호출
    private fun startStopwatch() {
        job = CoroutineScope(Dispatchers.Main).launch {
            getTickerFlow()
                .onEach {
                    elapsedTime += 10 // 10ms마다 경과 시간을 증가
                    updateDisplay() // 화면에 시간 업데이트
                }
                .launchIn(this) // 코루틴 내에서 flow 시작
        }
    }

    // 경과 시간을 업데이트하는 Flow를 생성
    private fun getTickerFlow(): Flow<Unit> = flow {
        while (isRunning) { // 10ms마다 Unit 값을 방출하는 Flow를 생성
            delay(10)
            emit(Unit)
        }
    }

    // 랩 기록 또는 리셋 처리
    private fun handleLapOrReset() {
        if (isRunning) { // 실행 중이면 현재 경과 시간을 기록
            val lapTime = formatTime(elapsedTime)
            lapRecords.add(lapTime)
            updateLapRecords()
        } else { // 중지된 상태면 스톱워치 초기화
            elapsedTime = 0L
            updateDisplay() // 초기화된 시간 업데이트
            btnStartReset.text = "Start" // Start로 변경
            btnLap.text = "Reset" // Reset으로 변경
            lapRecords.clear() // 랩 기록 초기화
            updateLapRecords() // 랩 기록 화면 업데이트
        }
    }

    // 경과 시간을 화면에 업데이트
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

    // 랩 기록을 화면에 업데이트
    private fun updateLapRecords() {
        val lapRecordText = lapRecords.joinToString("\n")
        tvLapRecords.text = lapRecordText
    }
}
