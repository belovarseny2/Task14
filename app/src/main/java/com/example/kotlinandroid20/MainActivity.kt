package com.example.kotlinandroid20

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

class MainActivity : ComponentActivity() {

    private val vm: CompassViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        vm.attachController(this, display)

        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                vm.startListening()
            }

            override fun onPause(owner: LifecycleOwner) {
                vm.stopListening()
            }
        })

        setContent {
            CompassScreen(vm = vm)
        }
    }
}