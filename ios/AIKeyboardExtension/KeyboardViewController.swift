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
    
    // English keyboard keys layout
    let englishKeys: [[Character]] = [
        ["q", "w", "e", "r", "t", "y", "u", "i", "o", "p"],
        ["a", "s", "d", "f", "g", "h", "j", "k", "l", ""],
        ["z", "x", "c", "v", "b", "n", "m", ",", ".", ""],
    ]
    
    // Current mode - starts with English QWERTY
    var isBengaliMode = false
    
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
        
        // Keys to display based on current mode
        let keys = isBengaliMode ? bengaliKeys : englishKeys
        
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
        
        // Add space bar
        let spaceY = startY + CGFloat(keys.count) * (keyHeight + 5)
        let spaceButton = createButton(title: "Space", x: view.frame.width/2 - 100, y: spaceY, width: 200, height: keyHeight)
        spaceButton.addTarget(self, action: #selector(spacePressed), for: .touchUpInside)
        keyboardView.addSubview(spaceButton)
        
        // Add backspace key
        let backspaceButton = createButton(title: "⌫", x: view.frame.width - 70, y: spaceY, width: 60, height: keyHeight)
        backspaceButton.addTarget(self, action: #selector(backspacePressed), for: .touchUpInside)
        keyboardView.addSubview(backspaceButton)
        
        // Add return key
        let returnButton = createButton(title: "Return", x: view.frame.width - 70, y: spaceY - keyHeight - 5, width: 60, height: keyHeight)
        returnButton.addTarget(self, action: #selector(returnPressed), for: .touchUpInside)
        keyboardView.addSubview(returnButton)
    }
    
    // Create a button with the specified properties
    func createButton(title: String, x: CGFloat, y: CGFloat, width: CGFloat, height: CGFloat) -> UIButton {
        let button = UIButton(type: .system)
        button.frame = CGRect(x: x, y: y, width: width, height: height)
        button.setTitle(title, for: .normal)
        
        // Check if this is a special key
        let isSpecialKey = ["EN", "বাংলা", "⌫", "Return", "123", "ABC", "#+=" ].contains(title)
        
        // Set appropriate styling
        if isSpecialKey {
            button.backgroundColor = UIColor(red: 0.83, green: 0.83, blue: 0.83, alpha: 1.0) // #D3D3D3
            button.setTitleColor(UIColor(red: 0.27, green: 0.27, blue: 0.27, alpha: 1.0), for: .normal) // #444444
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
            textDocumentProxy.insertText(title)
        }
    }
    
    // Handle space press
    @objc func spacePressed() {
        textDocumentProxy.insertText(" ")
    }
    
    // Handle backspace press
    @objc func backspacePressed() {
        textDocumentProxy.deleteBackward()
    }
    
    // Handle return key press
    @objc func returnPressed() {
        textDocumentProxy.insertText("\n")
    }
    
    // Switch between Bengali and English keyboard
    @objc func switchKeyboardMode() {
        isBengaliMode = !isBengaliMode
        createKeyboardLayout()
    }
}
