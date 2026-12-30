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

import java.util.Locale;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigProvider;

/**
 * HttpClientConfiguration pulling the configuration from AppPropertiesService
 */
public class PropertiesHttpClientConfiguration extends HttpClientConfiguration
{
	private static Logger _logger = LogManager.getLogger( );
	private static Config _config= ConfigProvider.getConfig( );
	
    /** The Constant PROPERTY_PROXY_HOST. */
    private static final String PROPERTY_PROXY_HOST = "httpAccess.proxyHost";

    /** The Constant PROPERTY_PROXY_PORT. */
    private static final String PROPERTY_PROXY_PORT = "httpAccess.proxyPort";

    /** The Constant PROPERTY_PROXY_USERNAME. */
    private static final String PROPERTY_PROXY_USERNAME = "httpAccess.proxyUserName";

    /** The Constant PROPERTY_PROXY_PASSWORD. */
    private static final String PROPERTY_PROXY_PASSWORD = "httpAccess.proxyPassword";

    /** The Constant PROPERTY_HOST_NAME. */
    private static final String PROPERTY_HOST_NAME = "httpAccess.hostName";

    /** The Constant PROPERTY_DOMAIN_NAME. */
    private static final String PROPERTY_DOMAIN_NAME = "httpAccess.domainName";

    /** The Constant PROPERTY_REALM. */
    private static final String PROPERTY_REALM = "httpAccess.realm";

    /** The Constant PROPERTY_NO_PROXY_FOR. */
    private static final String PROPERTY_NO_PROXY_FOR = "httpAccess.noProxyFor";

    /** The Constant PROPERTY_CONTENT_CHARSET. */
    private static final String PROPERTY_CONTENT_CHARSET = "httpAccess.contentCharset";

    /** The Constant PROPERTY_ELEMENT_CHARSET. */
    private static final String PROPERTY_ELEMENT_CHARSET = "httpAccess.elementCharset";

    /** The Constant PROPERTY_SOCKET_TIMEOUT. */
    private static final String PROPERTY_SOCKET_TIMEOUT = "httpAccess.socketTimeout";

    /** The Constant PROPERTY_CONNECTION_TIMEOUT. */
    private static final String PROPERTY_CONNECTION_TIMEOUT = "httpAccess.connectionTimeout";

    /** The Constant PROPERTY_CONNECTION_REQUEST_TIMEOUT. */
    private static final String PROPERTY_CONNECTION_REQUEST_TIMEOUT = "httpAccess.connectionRequestTimeout";

    /** The Constant PROPERTY_CONNECTION_POOL_MAX_TOTAL_CONNECTION. */
    private static final String PROPERTY_CONNECTION_POOL_MAX_TOTAL_CONNECTION = "httpAccess.connectionPoolMaxTotalConnections";

    /** The Constant PROPERTY_CONNECTION_POOL_MAX_TOTAL_CONNECTION_PER_HOST. */
    private static final String PROPERTY_CONNECTION_POOL_MAX_TOTAL_CONNECTION_PER_HOST = "httpAccess.connectionPoolMaxConnectionsPerHost";

    /** The Constant PROPERTY_CONNECTION_TIME_TO_LIVE */
    private static final String PROPERTY_CONNECTION_TIME_TO_LIVE = "httpAccess.connectionTimeToLive";

    /** The Constant PROPERTY_CONNECTION_TIME_TO_LIVE_UNIT */
    private static final String PROPERTY_CONNECTION_TIME_TO_LIVE_UNIT = "httpAccess.connectionTimeToLive.unit";

    /** The Constant PROPERTY_CONNECTION_IDLE_TIMEOUT */
    private static final String PROPERTY_CONNECTION_IDLE_TIMEOUT = "httpAccess.connectionIdleTimeout";

    /** The Constant PROPERTY_CONNECTION_IDLE_TIMEOUT_UNIT */
    private static final String PROPERTY_CONNECTION_IDLE_TIMEOUT_UNIT = "httpAccess.connectionIdleTimeout.unit";

    /** Default connection time to live, in minutes */
    private static final long DEFAULT_CONNECTION_TIME_TO_LIVE = 5;

    /** Default connection idle timeout, in minutes */
    private static final long DEFAULT_CONNECTION_IDLE_TIMEOUT = 1;

    /** Default unit of the connection time to live and idle timeout */
    private static final String DEFAULT_TIME_UNIT = "MINUTES";

    public PropertiesHttpClientConfiguration( )
    {
    	this.setProxyHost( _config.getOptionalValue( PROPERTY_PROXY_HOST, String.class ).orElse( null ) );
        this.setProxyPort( _config.getOptionalValue( PROPERTY_PROXY_PORT, String.class ).orElse( null ) );
        this.setProxyUserName( _config.getOptionalValue( PROPERTY_PROXY_USERNAME, String.class ).orElse( null ) );
        this.setProxyPassword( _config.getOptionalValue( PROPERTY_PROXY_PASSWORD, String.class ).orElse( null ) );
        this.setHostName( _config.getOptionalValue( PROPERTY_HOST_NAME, String.class ).orElse( null ) );
        this.setDomainName( _config.getOptionalValue( PROPERTY_DOMAIN_NAME, String.class ).orElse( null ) );
        this.setRealm( _config.getOptionalValue( PROPERTY_REALM, String.class ).orElse( null ) );
        this.setNoProxyFor( _config.getOptionalValue( PROPERTY_NO_PROXY_FOR, String.class ).orElse( null ) );
        this.setContentCharset( _config.getOptionalValue( PROPERTY_CONTENT_CHARSET, String.class ).orElse( null ) );
        this.setElementCharset( _config.getOptionalValue( PROPERTY_ELEMENT_CHARSET, String.class ).orElse( null ) );

        try
        {
            this.setSocketTimeout( StringUtils.isNotEmpty( _config.getOptionalValue( PROPERTY_SOCKET_TIMEOUT , String.class ).orElse( null )  )
                    ? Integer.parseInt( _config.getOptionalValue( PROPERTY_SOCKET_TIMEOUT , String.class ).orElse( null ) )
                    : null );
        }
        catch( NumberFormatException e )
        {
        	_logger.error( "Error during initialisation of socket timeout ", e );
        }

        try
        {
            this.setConnectionTimeout( StringUtils.isNotEmpty( _config.getOptionalValue( PROPERTY_CONNECTION_TIMEOUT , String.class ).orElse( null ) )
                    ? Integer.parseInt( _config.getOptionalValue( PROPERTY_CONNECTION_TIMEOUT , String.class ).orElse( null ) )
                    : null );

        }
        catch( NumberFormatException e )
        {
        	_logger.error( "Error during initialisation of connection timeout ", e );
        }
        try
        {
            this.setConnectionRequestTimeout( _config.getOptionalValue( PROPERTY_CONNECTION_REQUEST_TIMEOUT, Integer.class ).orElse( null ) );
        }
        catch( IllegalArgumentException e )
        {
            _logger.error( "Error during initialisation of connection request timeout ", e );
        }
        try
        {
            this.setConnectionPoolMaxTotalConnection(
                    StringUtils.isNotEmpty( _config.getOptionalValue( PROPERTY_CONNECTION_POOL_MAX_TOTAL_CONNECTION , String.class ).orElse( null ) )
                            ? Integer.parseInt( _config.getOptionalValue( PROPERTY_CONNECTION_POOL_MAX_TOTAL_CONNECTION , String.class ).orElse( null ) )
                            : null );
        }
        catch( NumberFormatException e )
        {
        	_logger.error( "Error during initialisation of Connection Pool Max Total Connection ", e );
        }
        try
        {
            this.setConnectionPoolMaxConnectionPerHost(
                    StringUtils.isNotEmpty( _config.getOptionalValue( PROPERTY_CONNECTION_POOL_MAX_TOTAL_CONNECTION_PER_HOST , String.class ).orElse( null ) )
                            ? Integer.parseInt( _config.getOptionalValue( PROPERTY_CONNECTION_POOL_MAX_TOTAL_CONNECTION_PER_HOST , String.class ).orElse( null ) )
                            : null );
        }
        catch( NumberFormatException e )
        {
        	_logger.error( "Error during initialisation of Connection Pool Max Total Connection Per Host ", e );
        }
        this.setConnectionIdleTimeout( getPropertyLong( PROPERTY_CONNECTION_IDLE_TIMEOUT, DEFAULT_CONNECTION_IDLE_TIMEOUT ) );
        try
        {
            this.setConnectionIdleTimeoutUnit( getPropertyTimeUnit( PROPERTY_CONNECTION_IDLE_TIMEOUT_UNIT ) );
        }
        catch( IllegalArgumentException e )
        {
            _logger.error( "Error during initialisation of Connection Pool idle timeout unit", e );
            this.setConnectionIdleTimeout( null );
        }
        this.setConnectionTimeToLive( getPropertyLong( PROPERTY_CONNECTION_TIME_TO_LIVE, DEFAULT_CONNECTION_TIME_TO_LIVE ) );
        try
        {
            this.setConnectionTimeToLiveUnit( getPropertyTimeUnit( PROPERTY_CONNECTION_TIME_TO_LIVE_UNIT ) );
        }
        catch( IllegalArgumentException e )
        {
            _logger.error( "Error during initialisation of Connection Pool time to live unit", e );
            this.setConnectionTimeToLive( null );
        }
    }

    /**
     * Reads a long property, falling back to the default value when the value is missing or is not a valid long, so that a misconfiguration
     * never prevents the service from starting
     *
     * @param strProperty
     *            the property name
     * @param lDefault
     *            the default value
     * @return the property value, or the default value if missing or invalid
     */
    private static long getPropertyLong( String strProperty, long lDefault )
    {
        try
        {
            return _config.getOptionalValue( strProperty, Long.class ).orElse( lDefault );
        }
        catch( IllegalArgumentException e )
        {
            _logger.error( "Invalid value for " + strProperty + ", the default value " + lDefault + " is used", e );
            return lDefault;
        }
    }

    /**
     * Reads a time unit property, as the name of a {@link TimeUnit} constant in any case
     *
     * @param strProperty
     *            the property name
     * @return the time unit, {@link TimeUnit#MINUTES} if missing
     * @throws IllegalArgumentException
     *             if the value is not the name of a {@link TimeUnit} constant
     */
    private static TimeUnit getPropertyTimeUnit( String strProperty )
    {
        String strUnit = _config.getOptionalValue( strProperty, String.class ).orElse( DEFAULT_TIME_UNIT );
        return TimeUnit.valueOf( strUnit.trim( ).toUpperCase( Locale.ROOT ) );
    }
}
