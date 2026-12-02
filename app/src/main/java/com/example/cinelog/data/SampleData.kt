package com.example.cinelog.data

import com.example.cinelog.data.local.Movie

object SampleData {
    val movies = listOf(
        Movie(1, "Inception", null, "2010-07-16", "A thief who steals secrets through dreams gets one last job."),
        Movie(2, "Interstellar", null, "2014-11-07", "Explorers travel through a wormhole to save humanity."),
        Movie(3, "Parasite", null, "2019-05-30", "A poor family schemes its way into a wealthy household."),
        Movie(4, "The Matrix", null, "1999-03-31", "A hacker discovers reality is a simulation."),
        Movie(5, "Whiplash", null, "2014-10-10", "A young drummer faces an abusive instructor."),
        Movie(6, "Spirited Away", null, "2001-07-20", "A girl wanders into a world of spirits."),
        Movie(7, "Dune", null, "2021-10-22", "A noble family takes control of a desert planet."),
        Movie(8, "Arrival", null, "2016-11-11", "A linguist tries to communicate with visitors from space."),
        Movie(9, "Joker", null, "2019-10-04", "A failed comedian descends into madness.")
    )
}