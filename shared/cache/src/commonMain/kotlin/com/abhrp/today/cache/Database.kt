package com.abhrp.today.cache

import app.cash.sqldelight.db.SqlDriver

class Database(driver: SqlDriver) {
  constructor(databaseDriverFactory: DatabaseDriverFactory) : this(databaseDriverFactory.createDriver())

  private val database = TodayDatabase(driver)
  private val _dbQuery = database.todayDatabaseQueries

  val dbQuery = _dbQuery
}
