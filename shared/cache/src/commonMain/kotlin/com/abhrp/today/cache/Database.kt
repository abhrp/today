package com.abhrp.today.cache

class Database(databaseDriverFactory: DatabaseDriverFactory) {
  private val database = TodayDatabase(databaseDriverFactory.createDriver())
  private val _dbQuery = database.todayDatabaseQueries

  val dbQuery = _dbQuery
}