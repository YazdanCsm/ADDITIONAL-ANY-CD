package com.additionalany.app.data.remote

import com.additionalany.app.data.model.Store

class StoreBlockedException(val store: Store, val code: Int) :
    Exception("Store $store blocked with HTTP $code")
