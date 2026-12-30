/*
 * Copyright (c) 2002-2026, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.util.httpaccess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * Tests the reading of the connection pool properties
 */
public class PropertiesHttpClientConfigurationTest
{
    private static final String TTL = "httpAccess.connectionTimeToLive";
    private static final String TTL_UNIT = "httpAccess.connectionTimeToLive.unit";
    private static final String REQUEST = "httpAccess.connectionRequestTimeout";
    private static final String IDLE = "httpAccess.connectionIdleTimeout";
    private static final String IDLE_UNIT = "httpAccess.connectionIdleTimeout.unit";

    @AfterEach
    public void clearProperties( )
    {
        System.clearProperty( TTL );
        System.clearProperty( TTL_UNIT );
        System.clearProperty( REQUEST );
        System.clearProperty( IDLE );
        System.clearProperty( IDLE_UNIT );
    }

    @Test
    public void testDefaultValues( )
    {
        PropertiesHttpClientConfiguration configuration = new PropertiesHttpClientConfiguration( );
        assertEquals( Long.valueOf( 5 ), configuration.getConnectionTimeToLive( ) );
        assertEquals( TimeUnit.MINUTES, configuration.getConnectionTimeToLiveUnit( ) );
        assertEquals( Long.valueOf( 1 ), configuration.getConnectionIdleTimeout( ) );
        assertEquals( TimeUnit.MINUTES, configuration.getConnectionIdleTimeoutUnit( ) );
    }

    @Test
    public void testConfiguredValues( )
    {
        System.setProperty( TTL, "30" );
        System.setProperty( TTL_UNIT, "seconds" );
        System.setProperty( IDLE, "10" );
        System.setProperty( IDLE_UNIT, "SECONDS" );
        PropertiesHttpClientConfiguration configuration = new PropertiesHttpClientConfiguration( );
        assertEquals( Long.valueOf( 30 ), configuration.getConnectionTimeToLive( ) );
        assertEquals( TimeUnit.SECONDS, configuration.getConnectionTimeToLiveUnit( ) );
        assertEquals( Long.valueOf( 10 ), configuration.getConnectionIdleTimeout( ) );
        assertEquals( TimeUnit.SECONDS, configuration.getConnectionIdleTimeoutUnit( ) );
    }

    @Test
    public void testInvalidValuesFallBackToDefaults( )
    {
        System.setProperty( TTL, "5m" );
        System.setProperty( IDLE, "1s" );
        PropertiesHttpClientConfiguration configuration = new PropertiesHttpClientConfiguration( );
        assertEquals( Long.valueOf( 5 ), configuration.getConnectionTimeToLive( ) );
        assertEquals( Long.valueOf( 1 ), configuration.getConnectionIdleTimeout( ) );
    }

    @Test
    public void testConnectionRequestTimeout( )
    {
        assertNull( new PropertiesHttpClientConfiguration( ).getConnectionRequestTimeout( ) );
        System.setProperty( REQUEST, "1000" );
        assertEquals( Integer.valueOf( 1000 ), new PropertiesHttpClientConfiguration( ).getConnectionRequestTimeout( ) );
        System.setProperty( REQUEST, "1s" );
        assertNull( new PropertiesHttpClientConfiguration( ).getConnectionRequestTimeout( ) );
    }

    @Test
    public void testInvalidUnitDisablesTheSetting( )
    {
        System.setProperty( IDLE, "10" );
        System.setProperty( IDLE_UNIT, "secondes" );
        PropertiesHttpClientConfiguration configuration = new PropertiesHttpClientConfiguration( );
        assertNull( configuration.getConnectionIdleTimeout( ) );
        assertEquals( Long.valueOf( 5 ), configuration.getConnectionTimeToLive( ) );
    }
}
