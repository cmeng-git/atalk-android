/*
 * Copyright @ 2015 Atlassian Pty Ltd
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.atalk.util.swing;

import javax.swing.JPanel;

/**
 * Represents a <code>JPanel</code> which sets its <code>opaque</code> property to <code>false</code>
 * during its initialization.
 *
 * @author Yana Stamcheva
 * @author Eng Chong Meng
 */
public class TransparentPanel extends JPanel {
    /**
     * Initializes a new <code>TransparentPanel</code> instance.
     */
    public TransparentPanel() {
        setOpaque(false);
    }
}

