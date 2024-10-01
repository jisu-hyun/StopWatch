package com.example.stopwatch

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.ticker
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.consumeAsFlow

class ChannelFragment : Fragment() {
    private lateinit var tvTime: TextView // 시간 표시할 TextView
    private lateinit var btnStartReset: Button // 시작/초기화 버튼
    private lateinit var btnLap: Button // 랩 기록 버튼
    private lateinit var tvLapRecords: TextView // 랩 기록 표시할 TextView
    private lateinit var tvChannelMessage: TextView // 상태 메시지 표시할 TextView

    private var elapsedTime = 0L // 스톱워치 경과 시간
    private var isRunning = false // 스톱워치 실행 상태
    private var job: Job? = null // 코루틴 작업 관리
    private val lapRecords = mutableListOf<String>() // 랩 타임 저장

    private var tickerChannel: ReceiveChannel<Unit>? = null // ticker 채널

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_channel, container, false)

        tvTime = view.findViewById(R.id.tvTime)
        btnStartReset = view.findViewById(R.id.btnStartReset)
        btnLap = view.findViewById(R.id.btnLap)
        tvLapRecords = view.findViewById(R.id.tvLapRecords)
        tvChannelMessage = view.findViewById(R.id.tvChannelMessage)

        // 버튼 클릭 리스너 설정
        btnStartReset.setOnClickListener { toggleStopwatch() }
        btnLap.setOnClickListener { handleLapOrReset() }

        return view
    }

    private fun toggleStopwatch() {
        if (isRunning) {
            // 스톱워치 중지
            isRunning = false
            stopTicker() // ticker 중지
            btnStartReset.text = "Start" // 버튼 텍스트를 Start로 변경
            btnLap.text = "Reset" // 버튼 텍스트를 Reset으로 변경
            tvChannelMessage.text = "" // 상태 메시지 초기화
        } else {
            // 스톱워치 시작
            isRunning = true
            startStopwatch() // 스톱워치 시작
            btnStartReset.text = "Stop" // 버튼 텍스트를 Stop으로 변경
            btnLap.text = "Lap" // 버튼 텍스트를 Lap으로 변경
        }
    }

    private fun startStopwatch() {
        // 10ms 간격으로 신호를 보내는 ticker 채널 생성
        tickerChannel = ticker(10) // 10ms마다 신호 전송
        job = CoroutineScope(Dispatchers.Main).launch {
            tickerChannel?.consumeAsFlow()?.collect {
                elapsedTime += 10 // 경과 시간 10ms 증가
                updateDisplay() // 시간 표시 업데이트
            }
        }
    }

    private fun stopTicker() {
        tickerChannel?.cancel() // ticker 채널 취소
        tickerChannel = null // ticker 채널 초기화
        job?.cancel() // 코루틴 작업 취소
    }

    private fun handleLapOrReset() {
        if (isRunning) {
            // 실행 중일 때는 랩 타임 기록
            recordLapTime()
        } else {
            // 중지 상태일 때는 스톱워치 초기화
            resetStopwatch()
        }
    }

    private fun recordLapTime() {
        val lapTime = formatTime(elapsedTime) // 경과 시간을 포맷하여 랩 타임으로 기록
        lapRecords.add(lapTime) // 랩 타임 저장
        updateLapRecords() // 랩 기록 표시 업데이트
    }

    private fun resetStopwatch() {
        stopTicker() // ticker 중지
        elapsedTime = 0L // 경과 시간 초기화
        isRunning = false // 실행 상태 초기화
        btnStartReset.text = "Start" // Start로 변경
        btnLap.text = "Reset" // Reset으로 변경
        lapRecords.clear() // 랩 기록 초기화
        updateDisplay() // 시간 표시 업데이트
        updateLapRecords() // 랩 기록 표시 업데이트
    }

    private fun updateDisplay() {
        tvTime.text = formatTime(elapsedTime) // 시간 표시 업데이트
    }

    private fun formatTime(elapsedTime: Long): String {
        val minutes = (elapsedTime / 60000).toString().padStart(2, '0') // 분 계산
        val seconds = ((elapsedTime % 60000) / 1000).toString().padStart(2, '0') // 초 계산
        val milliseconds = ((elapsedTime % 1000) / 10).toString().padStart(2, '0') // 밀리초 계산
        return "$minutes:$seconds:$milliseconds" // 포맷된 시간 반환
    }

    private fun updateLapRecords() {
        val lapRecordText = lapRecords.joinToString("\n") // 랩 기록을 문자열로 변환
        tvLapRecords.text = lapRecordText // 랩 기록 표시 업데이트
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopTicker() // 뷰가 파괴될 때 ticker 중지
    }
}
