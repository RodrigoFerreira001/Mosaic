package dev.catbit.mosaic.client.test.support

import org.koin.core.module.Module

/** The bindings a platform's host app gives the client graph, such as Android's `Context`. */
expect val platformTestModule: Module
