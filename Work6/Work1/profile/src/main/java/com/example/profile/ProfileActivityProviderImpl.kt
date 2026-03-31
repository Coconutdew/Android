package com.example.work1

import com.example.profile.ProfileActivityProvider

class ProfileActivityProviderImpl : ProfileActivityProvider {
    override fun getMainActivityClass(): Class<*> {
        return MainActivity::class.java
    }
}