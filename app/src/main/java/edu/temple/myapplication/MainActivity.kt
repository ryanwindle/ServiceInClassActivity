package edu.temple.myapplication

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.TextView
import kotlin.concurrent.timer

class MainActivity : AppCompatActivity() {

    lateinit var actionStart: MenuItem

    private val defaultValue = 20

    lateinit var startButton: Button

    lateinit var stopButton: Button

    lateinit var timerTextView: TextView

    private var timerBinder: TimerService.TimerBinder? = null
    var isConnected = false

    val timerHandler = Handler(Looper.getMainLooper()) {
        timerTextView.text = it.what.toString()
        true
    }

    val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            timerBinder = service as TimerService.TimerBinder
            timerBinder?.setHandler(timerHandler)
            isConnected = true
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            timerBinder = null
            isConnected = false
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        timerTextView = findViewById<TextView>(R.id.textView)


        val intent = Intent(this, TimerService::class.java)
        bindService(intent, serviceConnection, BIND_AUTO_CREATE)

        startButton = findViewById<Button>(R.id.startButton)
        startButton.setOnClickListener {
            if (isConnected){
                val savedValue = timerBinder?.getSavedValue() ?: -1
                val startValue = if (savedValue != -1) savedValue else defaultValue
                timerBinder?.start(startValue)
            }

        }

        stopButton = findViewById<Button>(R.id.stopButton)
        stopButton.setOnClickListener {
            if (isConnected){
                timerBinder?.pause()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        bindService(
            Intent(this, TimerService::class.java),
            serviceConnection,
            BIND_AUTO_CREATE
        )
    }

    override fun onStop() {
        super.onStop()
        if (isConnected) {
            unbindService(serviceConnection)
        }
        isConnected = false
    }

//    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
//
//        menuInflater.inflate(R.menu.main, menu)
//
//        return super.onCreateOptionsMenu(menu)
//    }

//    override fun onOptionsItemSelected(item: MenuItem): Boolean {
//
//        return when (item.itemId){
//
//            R.id.actionStart -> {
//                actionStart=item
//                if (!timerBinder.isRunning) {
//                    timerBinder.start(100)
//                    item.setIcon(R.drawable.pause_24px)
//                    startButton.text = "Pause"
//                } else {
//                    timerBinder.pause()
//                    item.setIcon(R.drawable.play_arrow_24px)
//                    startButton.text = "Unpause"
//                }
//                true
//            }
//
//            R.id.actionStop -> {
//                timerBinder.stop()
//                startButton.text = "Start"
//                true
//            }
//            else -> false
//        }
//    }
}