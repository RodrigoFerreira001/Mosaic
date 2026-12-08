package dev.catbit.mosaic.server.builder.tile.builders.grouping

import dev.catbit.mosaic.core.data.schemas.tile.style.GridCellsSchema

/** `GridCells.Fixed`: exactly [count] cells of equal size across the cross axis. */
fun fixedGridCells(count: Int): GridCellsSchema = GridCellsSchema.Fixed(count)

/** `GridCells.Adaptive`: as many cells as fit, each at least [minSize] dp. */
fun adaptiveGridCells(minSize: Int): GridCellsSchema = GridCellsSchema.Adaptive(minSize)

/** `GridCells.FixedSize`: as many cells as fit, each exactly [size] dp. */
fun fixedSizeGridCells(size: Int): GridCellsSchema = GridCellsSchema.FixedSize(size)
