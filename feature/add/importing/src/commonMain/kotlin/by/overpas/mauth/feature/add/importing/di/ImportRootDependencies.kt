package by.overpas.mauth.feature.add.importing.di

import by.overpas.mauth.core.account.result.AccountResults
import by.overpas.mauth.feature.add.importing.ImportNavigator

interface ImportRootDependencies {

    val importNavigator: ImportNavigator

    val accountResults: AccountResults
}
