package by.overpas.mauth.feature.edit.di

import by.overpas.mauth.core.account.result.AccountResults
import by.overpas.mauth.feature.edit.EditAccountNavigator

interface EditAccountFlowDependencies {

    val editAccountNavigator: EditAccountNavigator

    val accountResults: AccountResults
}
