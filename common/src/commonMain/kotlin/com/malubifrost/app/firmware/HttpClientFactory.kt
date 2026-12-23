package com.malubifrost.app.firmware

import io.ktor.client.HttpClient

expect fun createHttpClient(): HttpClient
