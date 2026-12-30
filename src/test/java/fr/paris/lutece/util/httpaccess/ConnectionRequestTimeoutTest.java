/*
 * Copyright (c) 2002-2025, City of Paris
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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpServer;

/**
 * The wait for a free connection, when all those of the pool are used by a server that does not answer
 */
public class ConnectionRequestTimeoutTest
{
    private final CountDownLatch _called = new CountDownLatch( 1 );
    private final CountDownLatch _end = new CountDownLatch( 1 );
    private final ExecutorService _executor = Executors.newCachedThreadPool( );
    private HttpServer _server;

    @BeforeEach
    void startServer( ) throws Exception
    {
        _server = HttpServer.create( new InetSocketAddress( InetAddress.getLoopbackAddress( ), 0 ), 0 );
        _server.setExecutor( _executor );
        _server.createContext( "/", exchange -> {
            _called.countDown( );
            try
            {
                _end.await( 30, TimeUnit.SECONDS );
            }
            catch( InterruptedException e )
            {
                Thread.currentThread( ).interrupt( );
            }
            exchange.sendResponseHeaders( 200, -1 );
            exchange.close( );
        } );
        _server.start( );
    }

    @AfterEach
    void stopServer( )
    {
        _end.countDown( );
        _server.stop( 0 );
        _executor.shutdownNow( );
    }

    @Test
    void testWaitIsLimited( ) throws Exception
    {
        Future<?> second = secondCall( 500 );

        Exception e = assertThrows( Exception.class, ( ) -> second.get( 5, TimeUnit.SECONDS ) );
        assertFalse( e instanceof TimeoutException, "the second call still waits for a connection" );
        assertTrue( e.getCause( ) instanceof HttpAccessException, String.valueOf( e.getCause( ) ) );
    }

    @Test
    void testNoLimitByDefault( ) throws Exception
    {
        Future<?> second = secondCall( null );

        assertThrows( TimeoutException.class, ( ) -> second.get( 2, TimeUnit.SECONDS ) );
        _end.countDown( );
        second.get( 5, TimeUnit.SECONDS );
    }

    private Future<?> secondCall( Integer nConnectionRequestTimeout ) throws InterruptedException
    {
        HttpClientConfiguration configuration = new HttpClientConfiguration( );
        configuration.setConnectionPoolMaxTotalConnection( 1 );
        configuration.setConnectionPoolMaxConnectionPerHost( 1 );
        configuration.setConnectionRequestTimeout( nConnectionRequestTimeout );
        HttpAccess httpAccess = new HttpAccess( new HttpAccessService( configuration ) );
        String strUrl = "http://localhost:" + _server.getAddress( ).getPort( ) + "/";
        _executor.submit( ( ) -> httpAccess.doGet( strUrl ) );
        assertTrue( _called.await( 5, TimeUnit.SECONDS ) );
        return _executor.submit( ( ) -> httpAccess.doGet( strUrl ) );
    }
}
