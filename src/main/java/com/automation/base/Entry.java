package com.automation.base;

import com.automation.utils.ConfigReader;
import com.automation.utils.Constants;
import com.salesforce.oauth.SalesforceAuth;

import java.io.IOException;

public class Entry {
    public static void main(String[] args) {

        //String cKey = "3MVG9rZjd7MXFdLjA_7jb2gBpDSxfO1z5_rPQ.ISJHjjpBMjuHOQxusIxH3bFiIjjifGK7YjoXinGU90vPAU4";
        //String cSec = "CE6AE10C81FAE7F4716FA8C40A4993C7B605329A1E639380C65358CB5C59629C";
        String cKey = ConfigReader.read(Constants.CONFIG_FILE_PATH,"sf_cKey");
        String cSec = ConfigReader.read(Constants.CONFIG_FILE_PATH,"sf_cSecret");

        SalesforceAuth auth = new SalesforceAuth(cKey, cSec,false);
        String sfURL = auth.start();
        System.out.println(sfURL);
    }
}
