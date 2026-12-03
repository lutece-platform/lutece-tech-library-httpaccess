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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.io.HttpClientConnectionManager;
import org.junit.jupiter.api.Test;

/**
 * Pool settings of HttpAccessService (LUT-35905): unit defaults and connection manager of a subclass
 */
public class HttpAccessServicePoolTest
{
    private static final class OwnManagerHttpAccessService extends HttpAccessService
    {
        // set in getHttpClientBuilder( ): the super constructor may build the client before the fields of the subclass are initialized
        private PoolingHttpClientConnectionManager _manager;
        private HttpClientBuilder _builder;

        OwnManagerHttpAccessService( HttpClientConfiguration configuration )
        {
            super( configuration );
        }

        @Override
        protected HttpClientBuilder getHttpClientBuilder( )
        {
            _manager = new PoolingHttpClientConnectionManager( );
            _builder = HttpClients.custom( ).setConnectionManager( _manager );
            return _builder;
        }
    }

    private static HttpClientConnectionManager connectionManagerOf( HttpClientBuilder builder ) throws ReflectiveOperationException
    {
        Field field = HttpClientBuilder.class.getDeclaredField( "connManager" );
        field.setAccessible( true );
        return (HttpClientConnectionManager) field.get( builder );
    }

    @Test
    public void testUnitsDefaultToMinutes( )
    {
        HttpClientConfiguration configuration = new HttpClientConfiguration( );
        assertEquals( TimeUnit.MINUTES, configuration.getConnectionTimeToLiveUnit( ) );
        assertEquals( TimeUnit.MINUTES, configuration.getConnectionIdleTimeoutUnit( ) );
        configuration.setConnectionTimeToLiveUnit( TimeUnit.SECONDS );
        assertEquals( TimeUnit.SECONDS, configuration.getConnectionTimeToLiveUnit( ) );
    }

    @Test
    public void testTimeToLiveAndIdleTimeoutWithoutUnitBuildAClient( ) throws IOException
    {
        HttpClientConfiguration configuration = new HttpClientConfiguration( );
        configuration.setConnectionTimeToLive( 5L );
        configuration.setConnectionIdleTimeout( 1L );
        // before LUT-35905 rework: NullPointerException on the missing unit
        new HttpAccessService( configuration ).getHttpClient( ).close( );
    }

    @Test
    public void testConnectionManagerOfASubclassIsKept( ) throws IOException, ReflectiveOperationException
    {
        HttpClientConfiguration configuration = new HttpClientConfiguration( );
        configuration.setConnectionTimeToLive( 5L );
        configuration.setConnectionPoolMaxTotalConnection( 3 );
        OwnManagerHttpAccessService service = new OwnManagerHttpAccessService( configuration );
        service.getHttpClient( ).close( );
        assertSame( service._manager, connectionManagerOf( service._builder ) );
    }

    @Test
    public void testHasConnectionManager( )
    {
        HttpAccessService service = new HttpAccessService( new HttpClientConfiguration( ) );
        assertFalse( service.hasConnectionManager( HttpClients.custom( ) ) );
        assertTrue( service.hasConnectionManager( HttpClients.custom( ).setConnectionManager( new PoolingHttpClientConnectionManager( ) ) ) );
    }
}
