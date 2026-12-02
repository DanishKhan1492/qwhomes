package com.qwhomes.qwhomeskotlin.config

class QWContext {
    private var userId: Long? = null
    private var firstName: String? = ""
    private var lastName:  String? = ""
    private var email:     String? = ""

    fun userId(userId: Long): QWContext {
        this.userId = userId
        return this
    }

    fun firstName(firstName: String): QWContext {
        this.firstName = firstName
        return this
    }

    fun lastName(lastName: String): QWContext {
        this.lastName = lastName
        return this
    }

    fun email(email: String): QWContext {
        this.email = email
        return this
    }

    companion object {
        private val CONTEXT = ThreadLocal<QWContext>()
        fun get(): QWContext? = CONTEXT.get()
        fun set(context: QWContext) = CONTEXT.set(context)
        fun clear() = CONTEXT.remove()
    }
}