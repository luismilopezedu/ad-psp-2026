package com.salesianostriana.dam.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

public class JwtKeyManager {

    public static String SECRETO = "elsecretoquemasmegustaeseliberico";


    //HMAC-SHA256
    public static SecretKey obtenerClaveSecreta() {
        //return Jwts.SIG.HS256.key().build();
        return Keys.hmacShaKeyFor(SECRETO.getBytes());
    }

}
