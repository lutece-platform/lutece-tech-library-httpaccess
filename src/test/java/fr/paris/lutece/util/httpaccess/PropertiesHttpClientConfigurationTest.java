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

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import org.junit.AfterClass;
import org.junit.Test;

import fr.paris.lutece.portal.service.util.AppPathService;
import fr.paris.lutece.portal.service.util.AppPropertiesService;

/**
 * Tests the reading of the connection pool properties
 */
public class PropertiesHttpClientConfigurationTest
{
    private static PropertiesHttpClientConfiguration load( String strProperties ) throws IOException
    {
        Path webapp = Files.createTempDirectory( "httpaccess" );
        Path plugins = Files.createDirectories( webapp.resolve( "conf/plugins" ) );
        Files.write( plugins.resolve( "httpaccess.properties" ), strProperties.getBytes( StandardCharsets.UTF_8 ) );
        AppPathService.init( webapp.toString( ) );
        AppPropertiesService.init( "conf/" );
        return new PropertiesHttpClientConfiguration( );
    }

    @AfterClass
    public static void resetLutece( )
    {
        try
        {
            AppPathService.init( "" );
            AppPropertiesService.init( "" );
        }
        catch( Exception e )
        {
            // ignore
        }
    }

    @Test
    public void testDefaultValues( ) throws IOException
    {
        PropertiesHttpClientConfiguration configuration = load( "" );
        assertEquals( Long.valueOf( 5 ), configuration.getConnectionTimeToLive( ) );
        assertEquals( TimeUnit.MINUTES, configuration.getConnectionTimeToLiveUnit( ) );
        assertEquals( Long.valueOf( 1 ), configuration.getConnectionIdleTimeout( ) );
        assertEquals( TimeUnit.MINUTES, configuration.getConnectionIdleTimeoutUnit( ) );
    }

    @Test
    public void testConfiguredValues( ) throws IOException
    {
        PropertiesHttpClientConfiguration configuration = load( "httpAccess.connectionTimeToLive=30\n"
                + "httpAccess.connectionTimeToLive.unit=seconds\n" + "httpAccess.connectionIdleTimeout=10\n"
                + "httpAccess.connectionIdleTimeout.unit=SECONDS\n" );
        assertEquals( Long.valueOf( 30 ), configuration.getConnectionTimeToLive( ) );
        assertEquals( TimeUnit.SECONDS, configuration.getConnectionTimeToLiveUnit( ) );
        assertEquals( Long.valueOf( 10 ), configuration.getConnectionIdleTimeout( ) );
        assertEquals( TimeUnit.SECONDS, configuration.getConnectionIdleTimeoutUnit( ) );
    }

    @Test
    public void testInvalidValuesFallBackToDefaults( ) throws IOException
    {
        PropertiesHttpClientConfiguration configuration = load( "httpAccess.connectionTimeToLive=5m\n" + "httpAccess.connectionIdleTimeout=1s\n" );
        assertEquals( Long.valueOf( 5 ), configuration.getConnectionTimeToLive( ) );
        assertEquals( Long.valueOf( 1 ), configuration.getConnectionIdleTimeout( ) );
    }
}
