package com.example.eduplatform.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest

val supabase: SupabaseClient = createSupabaseClient(
    supabaseUrl = "https://wqhumuctqcagnsgmxcog.supabase.co/rest/v1/",
    supabaseKey = "sb_publishable_uQux-vigCZp8fh13vsb0EQ_PsXoqJh0"
) {
    install(Auth)
    install(Postgrest)
}