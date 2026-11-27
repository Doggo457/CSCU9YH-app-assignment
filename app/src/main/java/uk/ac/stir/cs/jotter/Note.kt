package uk.ac.stir.cs.jotter

import java.time.LocalDate

data class Note(val id: Long, val date: LocalDate, val text: String)
