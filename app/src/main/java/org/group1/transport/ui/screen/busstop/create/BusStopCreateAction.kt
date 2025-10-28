package org.group1.transport.ui.screen.busstop.create

sealed class BusStopCreateAction {
    object Back: BusStopCreateAction()
    object EditItem: BusStopCreateAction()
}
