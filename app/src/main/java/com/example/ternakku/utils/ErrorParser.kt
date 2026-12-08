package com.example.tenakku.utils

import org.json.JSONObject
import retrofit2.Response

object ErrorParser {

    fun getErrorMessage(response: Response<*>): String {
        return try {
            val errorBody = response.errorBody()?.string()
            if (errorBody.isNullOrEmpty()) return "Terjadi kesalahan yang tidak diketahui"

            val jsonObject = JSONObject(errorBody)

            // 1. Cek format error dari express-validator (array 'errors')
            if (jsonObject.has("errors")) {
                val errorsArray = jsonObject.getJSONArray("errors")
                if (errorsArray.length() > 0) {
                    return errorsArray.getJSONObject(0).getString("msg")
                }
            }

            // 2. Cek format error custom (field 'message')
            if (jsonObject.has("message")) {
                return jsonObject.getString("message")
            }

            "Gagal memproses permintaan (${response.code()})"
        } catch (e: Exception) {
            "Format error tidak dikenali: ${response.code()}"
        }
    }
}