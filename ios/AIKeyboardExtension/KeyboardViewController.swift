import UIKit

class KeyboardViewController: UIInputViewController {
    
    // Main keyboard view
    var keyboardView: UIView!
    
    // Keyboard height
    let keyboardHeight: CGFloat = 300
    
    // Bengali keyboard keys layout
    let bengaliKeys: [[Character]] = [
        ["১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯", "০"],
        ["া", "ী", "ু", "ূ", "ৃ", "ে", "ৈ", "ো", "ৌ", "ঁ"],
        ["অ", "আ", "ই", "ঈ", "উ", "ঊ", "এ", "ঐ", "ও", "ঔ"],
        ["ক", "খ", "গ", "ঘ", "ঙ", "চ", "ছ", "জ", "ঝ", "ঞ"],
        ["ট", "ঠ", "ড", "ঢ", "ণ", "ত", "থ", "দ", "ধ", "ন"],
        ["প", "ফ", "ব", "ভ", "ম", "য", "র", "ল", "শ", "ষ"],
        ["স", "হ", "ড়", "ঢ়", "য়", "ং", "ঃ", "।", "॥", ""],
    ]
    
    // English keyboard keys layout - lowercase
    let englishKeysLower: [[Character]] = [
        ["q", "w", "e", "r", "t", "y", "u", "i", "o", "p"],
        ["a", "s", "d", "f", "g", "h", "j", "k", "l", ""],
        ["⇧", "z", "x", "c", "v", "b", "n", "m", ".", ""],
    ]
    
    // English keyboard keys layout - uppercase
    let englishKeysUpper: [[Character]] = [
        ["Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"],
        ["A", "S", "D", "F", "G", "H", "J", "K", "L", ""],
        ["⇧", "Z", "X", "C", "V", "B", "N", "M", ".", ""],
    ]
    
    // Current mode - starts with English QWERTY
    var isBengaliMode = false
    
    // Track shift state for capital letters
    var isShiftEnabled = false
    
    // Track caps lock state
    var isCapsLockEnabled = false
    
    // Track when to capitalize the next letter
    var shouldCapitalize = true
    
    // Track the last time shift was tapped
    var lastShiftTapTime: TimeInterval = 0
    
    // Track if special characters mode is active
    var isSpecialCharsMode = false
    
    // Special character keys layout
    let specialCharKeys: [[Character]] = [
        ["!", "@", "#", "$", "%", "^", "&", "*", "(", ")"],
        ["-", "_", "=", "+", "[", "]", "{", "}", "|", "\\"],
        [";", ":", "'", "\"", ",", ".", "<", ">", "/", "?"],
        ["~", "`", "€", "£", "¥", "₹", "©", "®", "™", "✓"],
    ]
    
    // Next keyboard button
    var nextKeyboardButton: UIButton!
    
    override func updateViewConstraints() {
        super.updateViewConstraints()
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        // Set up the keyboard view
        setupKeyboardView()
        
        // Create the keyboard layout
        createKeyboardLayout()
    }
    
    override func viewWillLayoutSubviews() {
        super.viewWillLayoutSubviews()
        nextKeyboardButton.isHidden = !needsInputModeSwitchKey
    }
    
    override func textDidChange(_ textInput: UITextInput?) {
        // Handle text changes if needed
    }
    
    // Setup the main keyboard view
    func setupKeyboardView() {
        // Create main keyboard container view
        keyboardView = UIView(frame: CGRect(x: 0, y: 0, width: view.frame.width, height: keyboardHeight))
        keyboardView.backgroundColor = UIColor(red: 0.96, green: 0.95, blue: 0.94, alpha: 1.0) // #F5F3F1
        view.addSubview(keyboardView)
        
        // Create next keyboard button
        nextKeyboardButton = UIButton(type: .system)
        nextKeyboardButton.setTitle("🌐", for: .normal)
        nextKeyboardButton.sizeToFit()
        nextKeyboardButton.translatesAutoresizingMaskIntoConstraints = false
        nextKeyboardButton.addTarget(self, action: #selector(handleInputModeList(from:with:)), for: .allTouchEvents)
        
        view.addSubview(nextKeyboardButton)
        
        NSLayoutConstraint.activate([
            nextKeyboardButton.leftAnchor.constraint(equalTo: view.leftAnchor, constant: 8),
            nextKeyboardButton.bottomAnchor.constraint(equalTo: view.bottomAnchor, constant: -8),
        ])
    }
    
    // Create the keyboard layout based on current mode
    func createKeyboardLayout() {
        // Clear any existing buttons first
        for subview in keyboardView.subviews {
            subview.removeFromSuperview()
        }
        
        // Add mode switch button
        let modeButton = createButton(title: isBengaliMode ? "EN" : "বাংলা", x: 5, y: 5, width: 60, height: 35)
        modeButton.addTarget(self, action: #selector(switchKeyboardMode), for: .touchUpInside)
        keyboardView.addSubview(modeButton)
        
        // Keys to display based on current mode and shift state
        let keys: [[Character]]
        if isBengaliMode {
            keys = bengaliKeys
        } else if isSpecialCharsMode {
            keys = specialCharKeys
        } else {
            keys = isShiftEnabled ? englishKeysUpper : englishKeysLower
        }
        
        // Calculate key dimensions
        let keyWidth = (view.frame.width - 20) / 10
        let keyHeight: CGFloat = 40
        let startY: CGFloat = 50 // Start after the mode button
        
        // Add keys for the current layout
        for (rowIndex, row) in keys.enumerated() {
            for (keyIndex, key) in row.enumerated() {
                if String(key) != "" {
                    let x = 10 + CGFloat(keyIndex) * keyWidth
                    let y = startY + CGFloat(rowIndex) * (keyHeight + 5)
                    
                    let keyButton = createButton(title: String(key), x: x, y: y, width: keyWidth - 5, height: keyHeight)
                    keyButton.addTarget(self, action: #selector(keyPressed), for: .touchUpInside)
                    keyboardView.addSubview(keyButton)
                }
            }
        }
        
        // Calculate position for bottom row
        let bottomRowY = startY + CGFloat(keys.count) * (keyHeight + 5)
        
        // Add special characters button
        let specialCharsButton = createButton(
            title: isSpecialCharsMode ? "ABC" : "!@#", 
            x: 10, 
            y: bottomRowY, 
            width: 60, 
            height: keyHeight
        )
        specialCharsButton.addTarget(self, action: #selector(specialCharsPressed), for: .touchUpInside)
        keyboardView.addSubview(specialCharsButton)
        
        // Add space bar
        let spaceButton = createButton(
            title: "Space", 
            x: view.frame.width/2 - 80, // Adjusted position
            y: bottomRowY, 
            width: 160, // Reduced width
            height: keyHeight
        )
        spaceButton.addTarget(self, action: #selector(spacePressed), for: .touchUpInside)
        keyboardView.addSubview(spaceButton)
        
        // Add backspace key
        let backspaceButton = createButton(title: "⌫", x: view.frame.width - 70, y: bottomRowY, width: 60, height: keyHeight)
        backspaceButton.addTarget(self, action: #selector(backspacePressed), for: .touchUpInside)
        keyboardView.addSubview(backspaceButton)
        
        // Add return key
        let returnButton = createButton(title: "Return", x: view.frame.width - 70, y: bottomRowY - keyHeight - 5, width: 60, height: keyHeight)
        returnButton.addTarget(self, action: #selector(returnPressed), for: .touchUpInside)
        keyboardView.addSubview(returnButton)
    }
    
    // Create a button with the specified properties
    func createButton(title: String, x: CGFloat, y: CGFloat, width: CGFloat, height: CGFloat) -> UIButton {
        let button = UIButton(type: .system)
        button.frame = CGRect(x: x, y: y, width: width, height: height)
        button.setTitle(title, for: .normal)
        
        // Check if this is a special key
        let isSpecialKey = ["EN", "বাংলা", "⌫", "Return", "123", "ABC", "#+=", "⇧", "!@#" ].contains(title)
        
        // Set appropriate styling
        if isSpecialKey {
            // Special styling for shift key based on mode
            if title == "⇧" {
                if isCapsLockEnabled {
                    // Caps lock mode - highlighted with underline
                    button.backgroundColor = UIColor(red: 0.4, green: 0.4, blue: 0.4, alpha: 1.0)
                    button.setTitleColor(UIColor.white, for: .normal)
                    
                    // Add underline to show caps lock is on
                    let attributedString = NSAttributedString(string: title, attributes: [.underlineStyle: NSUnderlineStyle.single.rawValue])
                    button.setAttributedTitle(attributedString, for: .normal)
                } else if isShiftEnabled {
                    // Single-shift mode
                    button.backgroundColor = UIColor(red: 0.4, green: 0.4, blue: 0.4, alpha: 1.0)
                    button.setTitleColor(UIColor.white, for: .normal)
                } else {
                    // Normal state
                    button.backgroundColor = UIColor(red: 0.83, green: 0.83, blue: 0.83, alpha: 1.0) // #D3D3D3
                    button.setTitleColor(UIColor(red: 0.27, green: 0.27, blue: 0.27, alpha: 1.0), for: .normal) // #444444
                }
            } else {
                button.backgroundColor = UIColor(red: 0.83, green: 0.83, blue: 0.83, alpha: 1.0) // #D3D3D3
                button.setTitleColor(UIColor(red: 0.27, green: 0.27, blue: 0.27, alpha: 1.0), for: .normal) // #444444
            }
        } else {
            button.backgroundColor = UIColor.white
            button.setTitleColor(UIColor.black, for: .normal)
        }
        
        // Style the space key differently
        if title == "Space" {
            button.setTitle("space", for: .normal)
            button.titleLabel?.font = UIFont.systemFont(ofSize: 16)
        } else {
            button.titleLabel?.font = UIFont.systemFont(ofSize: 18)
        }
        
        // Rounded corners and shadows
        button.layer.cornerRadius = 8
        button.clipsToBounds = false
        button.layer.shadowColor = UIColor.black.cgColor
        button.layer.shadowOffset = CGSize(width: 0, height: 1)
        button.layer.shadowOpacity = 0.2
        button.layer.shadowRadius = 1.5
        
        return button
    }
    
    // Handle key press
    @objc func keyPressed(_ sender: UIButton) {
        if let title = sender.title(for: .normal) {
            if title == "⇧" {
                // Handle shift key press
                shiftPressed()
            } else {
                // Handle text insertion with auto-capitalization
                var textToInsert = title
                
                // Check for period that will need capitalization after it
                if title == "." {
                    shouldCapitalize = true
                    textDocumentProxy.insertText(textToInsert)
                    return
                }
                
                // Auto-capitalize the first letter of sentence if needed
                if !isBengaliMode && shouldCapitalize && title.count == 1 && title.first!.isLetter {
                    // If we need to capitalize but shift isn't on, force uppercase for this character
                    if !isShiftEnabled {
                        textToInsert = title.uppercased()
                    }
                    shouldCapitalize = false
                }
                
                textDocumentProxy.insertText(textToInsert)
                
                // Turn off shift after typing a letter (but only if not in caps lock mode)
                if title.count == 1 && title.first!.isLetter && isShiftEnabled && !isCapsLockEnabled {
                    isShiftEnabled = false
                    createKeyboardLayout()
                }
            }
        }
    }
    
    // Handle space press
    @objc func spacePressed() {
        textDocumentProxy.insertText(" ")
        
        // Check if we need to enable capitalization after a period followed by space
        if shouldCapitalize {
            // Already set to capitalize, keep it that way
        } else {
            // Check if the previous character was a period
            if let beforeContext = textDocumentProxy.documentContextBeforeInput,
               beforeContext.hasSuffix(".") {
                shouldCapitalize = true
            }
        }
    }
    
    // Handle backspace press
    @objc func backspacePressed() {
        textDocumentProxy.deleteBackward()
        
        // Check if we're now at a position that requires capitalization
        if let beforeContext = textDocumentProxy.documentContextBeforeInput {
            // Check if we're at the start of text
            if beforeContext.isEmpty {
                shouldCapitalize = true
            }
            // Check if we're after a period and space
            else if beforeContext.hasSuffix(". ") || beforeContext.hasSuffix(".\n") {
                shouldCapitalize = true
            } else {
                shouldCapitalize = false
            }
        } else {
            // No context means we're at the start
            shouldCapitalize = true
        }
    }
    
    // Handle return key press
    @objc func returnPressed() {
        textDocumentProxy.insertText("\n")
        
        // Always capitalize after new line
        shouldCapitalize = true
    }
    
    // Switch between Bengali and English keyboard
    // Handle special characters button press
    @objc func specialCharsPressed() {
        isSpecialCharsMode = !isSpecialCharsMode
        createKeyboardLayout()
    }
    
    @objc func switchKeyboardMode() {
        isBengaliMode = !isBengaliMode
        isShiftEnabled = false // Reset shift state when switching keyboard modes
        isCapsLockEnabled = false // Reset caps lock when switching keyboard modes
        isSpecialCharsMode = false // Reset special chars mode when switching languages
        
        // When switching to English, check if we should capitalize
        if !isBengaliMode {
            if let beforeContext = textDocumentProxy.documentContextBeforeInput {
                if beforeContext.isEmpty || beforeContext.hasSuffix(". ") || beforeContext.hasSuffix(".\n") {
                    shouldCapitalize = true
                } else {
                    shouldCapitalize = false
                }
            } else {
                // No context means we're at the start
                shouldCapitalize = true
            }
        }
        
        createKeyboardLayout()
    }
    
    // Toggle shift key for uppercase/lowercase
    @objc func shiftPressed() {
        if !isBengaliMode {
            let currentTime = NSDate().timeIntervalSince1970
            
            // Check for double tap (within 0.5 seconds)
            if currentTime - lastShiftTapTime < 0.5 {
                // Double-tap detected - toggle caps lock
                isCapsLockEnabled = !isCapsLockEnabled
                isShiftEnabled = isCapsLockEnabled
            } else {
                // Single tap - toggle shift for one character if not in caps lock
                if !isCapsLockEnabled {
                    isShiftEnabled = !isShiftEnabled
                } else {
                    // If already in caps lock, disable it
                    isCapsLockEnabled = false
                    isShiftEnabled = false
                }
            }
            
            lastShiftTapTime = currentTime
            createKeyboardLayout()
        }
    }
}
