package com.malubifrost.app.firmware

import io.ktor.client.engine.HttpClientEngineFactory

expect fun httpEngineFactory(): HttpClientEngineFactory<*>
