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

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;

/**
 * A connection of the pool closed by the server just after its answer, without a word in the answer
 */
public class ClosedConnectionTest
{
    private static final String ANSWER = "HTTP/1.1 200 OK\r\nContent-Length: 2\r\n\r\nok";

    @Test
    void testConnectionIsCheckedBeforeEachUse( ) throws Exception
    {
        HttpClientConfiguration configuration = new HttpClientConfiguration( );
        configuration.setConnectionValidateAfterInactivity( 0L );
        HttpAccess httpAccess = new HttpAccess( new HttpAccessService( configuration ) );
        ExecutorService executor = Executors.newSingleThreadExecutor( );
        try ( ServerSocket server = new ServerSocket( 0, 50, InetAddress.getLoopbackAddress( ) ) )
        {
            executor.submit( ( ) -> {
                while ( true )
                {
                    answer( server );
                }
            } );
            String strUrl = "http://localhost:" + server.getLocalPort( ) + "/";

            assertEquals( "ok", httpAccess.doPost( strUrl, Map.of( "name", "value" ) ) );
            Thread.sleep( 300 );
            // a POST is not sent again by the HTTP client: without the check, this call fails
            assertEquals( "ok", httpAccess.doPost( strUrl, Map.of( "name", "value" ) ) );
        }
        finally
        {
            executor.shutdownNow( );
        }
    }

    private static void answer( ServerSocket server ) throws Exception
    {
        try ( Socket socket = server.accept( ) )
        {
            StringBuilder request = new StringBuilder( );
            while ( !request.toString( ).endsWith( "name=value" ) )
            {
                request.append( (char) socket.getInputStream( ).read( ) );
            }
            socket.getOutputStream( ).write( ANSWER.getBytes( StandardCharsets.US_ASCII ) );
        }
    }
}
