package com.mindmuscle

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class MindMuscleBackendApplication

fun main(args: Array<String>) {
    runApplication<MindMuscleBackendApplication>(*args)
}

