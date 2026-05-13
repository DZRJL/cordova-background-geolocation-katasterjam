/*
 * Copyright 2017 R3BL LLC.
 *
 * Licensed to the Apache Software Foundation (ASF) under one or more contributor
 * license agreements. See the NOTICE file distributed with this work for additional
 * information regarding copyright ownership. The ASF licenses this file to you under
 * the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed
 * under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR
 * CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 */

package com.marianhello.bgloc.service;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

// CommandId enumeration
// more info - http://blog.shamanland.com/2016/02/int-string-enum.html
@IntDef({
        CommandId.INVALID,
        CommandId.START,
        CommandId.START_FOREGROUND_SERVICE,
        CommandId.STOP,
        CommandId.STOP_FOREGROUND,
        CommandId.START_FOREGROUND,
        CommandId.CONFIGURE,
        CommandId.REGISTER_HEADLESS_TASK,
        CommandId.START_HEADLESS_TASK,
        CommandId.STOP_HEADLESS_TASK
})
@Retention(RetentionPolicy.SOURCE)
public @interface CommandId {
    int INVALID = -1;
    int START = 0;
    int START_FOREGROUND_SERVICE = 1;
    int STOP = 2;
    int STOP_FOREGROUND = 3;
    int START_FOREGROUND = 4;
    int CONFIGURE = 5;
    int REGISTER_HEADLESS_TASK = 6;
    int START_HEADLESS_TASK = 7;
    int STOP_HEADLESS_TASK = 8;
}
